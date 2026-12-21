"""A sky from real weather, rendered by Blender on the Shard (headless, Cycles on the GPU).

Run:  blender -b --factory-startup -P sky_render.py -- <out.png> <sun_elev_deg> <sun_az_deg> <low%> <mid%> <high%> <wind_dir_deg> [width height samples seed]

The camera stands in a field looking south, a little up, as the launcher's big sky does. The sky is Blender's physical sky
(the sun's height and direction decide its colour). Three cloud decks are volumes of noise: low (thick, grey-bottomed), mid
(thinner sheets), high (wispy). Each deck's cover from the weather (Open-Meteo's cloud_cover_low/mid/high, in %) sets how
much of its noise turns to cloud. The wind direction stretches the clouds along it. Nothing here runs on the stick: the
pictures it makes are baked on the Mac into small images the launcher can show.
"""
import bpy, sys, math

argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
OUT = argv[0] if argv else "C:/Users/hello/sky/test.png"
ELEV, AZ = float(argv[1]) if len(argv) > 1 else 12.0, float(argv[2]) if len(argv) > 2 else 200.0
LOW, MID, HIGH = (float(argv[i]) / 100 if len(argv) > i else d for i, d in ((3, 0.4), (4, 0.3), (5, 0.3)))
WIND = float(argv[6]) if len(argv) > 6 else 240.0
W, H = int(argv[7]) if len(argv) > 7 else 960, int(argv[8]) if len(argv) > 8 else 540
SAMPLES = int(argv[9]) if len(argv) > 9 else 96
SEED = int(argv[10]) if len(argv) > 10 else 7

for o in list(bpy.data.objects): bpy.data.objects.remove(o, do_unlink=True)
sc = bpy.context.scene
sc.render.engine = "CYCLES"
sc.cycles.samples = SAMPLES
sc.cycles.use_denoising = True
sc.cycles.volume_bounces = 2
sc.render.resolution_x, sc.render.resolution_y, sc.render.resolution_percentage = W, H, 100
sc.render.filepath = OUT
sc.render.image_settings.file_format = "PNG"
sc.view_settings.exposure = float(argv[11]) if len(argv) > 11 else -1.5
sc.view_settings.view_transform = "AgX" if "AgX" in [i.identifier for i in sc.view_settings.bl_rna.properties["view_transform"].enum_items] else "Filmic"

# the GPU, if Cycles can see it (OptiX first)
try:
    prefs = bpy.context.preferences.addons["cycles"].preferences
    for kind in ("OPTIX", "CUDA"):
        try:
            prefs.compute_device_type = kind; prefs.get_devices()
            if any(d.type == kind for d in prefs.devices):
                for d in prefs.devices: d.use = d.type == kind
                sc.cycles.device = "GPU"; print("device", kind); break
        except Exception as e: print("no", kind, e)
except Exception as e: print("gpu setup failed", e)

# the sky: physical, lit by the sun at ELEV, AZ
world = bpy.data.worlds.new("sky"); sc.world = world; world.use_nodes = True
nt = world.node_tree; nt.nodes.clear()
sky = nt.nodes.new("ShaderNodeTexSky")
types = [i.identifier for i in sky.bl_rna.properties["sky_type"].enum_items]
for t in ("MULTIPLE_SCATTERING", "NISHITA", "SINGLE_SCATTERING", "HOSEK_WILKIE"):
    if t in types: sky.sky_type = t; break
print("sky type", sky.sky_type, "of", types)
for name, val in (("sun_elevation", math.radians(ELEV)), ("sun_rotation", math.radians(AZ)), ("altitude", 60.0), ("air_density", 1.0), ("dust_density", 1.6), ("sun_intensity", 1.0)):
    if hasattr(sky, name):
        try: setattr(sky, name, val)
        except Exception as e: print("sky", name, e)
bg = nt.nodes.new("ShaderNodeBackground"); out = nt.nodes.new("ShaderNodeOutputWorld")
bg.inputs["Strength"].default_value = 1.0 if ELEV > -2 else 0.25
nt.links.new(sky.outputs[0], bg.inputs[0]); nt.links.new(bg.outputs[0], out.inputs[0])

# the sun as a light too, so the clouds are lit and shadowed by it (dimmer as it goes down; moonlight-blue below the horizon)
sun = bpy.data.objects.new("sun", bpy.data.lights.new("sun", "SUN")); sc.collection.objects.link(sun)
up = max(ELEV, -6.0)
sun.rotation_euler = (math.radians(90 - up), 0, math.radians(AZ + 180))
sun.data.energy = 4.0 * max(0.02, math.sin(math.radians(max(up, 0.5)))) if ELEV > 0 else 0.08
sun.data.color = (1.0, 0.82, 0.62) if 0 < ELEV < 12 else ((1.0, 0.97, 0.92) if ELEV >= 12 else (0.6, 0.7, 1.0))
sun.data.angle = math.radians(1.0)

def deck(name, base, thick, cover, scale, density, stretch, grey):
    """One layer of cloud: a flat box of volume, its noise thresholded by the cover."""
    if cover <= 0.01: return
    bpy.ops.mesh.primitive_cube_add(size=1)
    o = bpy.context.active_object; o.name = name
    o.scale = (60000, 60000, thick); o.location = (0, 20000, base + thick / 2)
    m = bpy.data.materials.new(name); m.use_nodes = True; n = m.node_tree; n.nodes.clear()
    co = n.nodes.new("ShaderNodeNewGeometry"); mp = n.nodes.new("ShaderNodeMapping")      # world position, in metres
    mp.inputs["Scale"].default_value = (1 / scale, 1 / (scale * stretch), 1 / (scale * 0.35))
    mp.inputs["Rotation"].default_value = (0, 0, math.radians(WIND))
    mp.inputs["Location"].default_value = (SEED * 13.7, SEED * 7.1, -base / scale)
    nz = n.nodes.new("ShaderNodeTexNoise"); nz.inputs["Scale"].default_value = 1.0; nz.inputs["Detail"].default_value = 12; nz.inputs["Roughness"].default_value = 0.62
    if "Lacunarity" in nz.inputs: nz.inputs["Lacunarity"].default_value = 2.2
    # cover decides where the noise becomes cloud; a short soft edge keeps the shapes crisp
    ramp = n.nodes.new("ShaderNodeValToRGB"); cr = ramp.color_ramp
    edge = 0.72 - 0.42 * cover
    cr.elements[0].position = max(0.0, edge - 0.03); cr.elements[0].color = (0, 0, 0, 1)
    cr.elements[1].position = min(1.0, edge + 0.05); cr.elements[1].color = (1, 1, 1, 1)
    # thinner toward the top and bottom of the deck, so it has a shape and a flat base
    sep = n.nodes.new("ShaderNodeSeparateXYZ"); gz = n.nodes.new("ShaderNodeMath"); gz.operation = "PINGPONG"
    prof = n.nodes.new("ShaderNodeMapRange")
    mul = n.nodes.new("ShaderNodeMath"); mul.operation = "MULTIPLY"
    mul2 = n.nodes.new("ShaderNodeMath"); mul2.operation = "MULTIPLY"; mul2.inputs[1].default_value = density
    vol = n.nodes.new("ShaderNodeVolumePrincipled"); vol.inputs["Color"].default_value = (grey, grey, grey * 1.02, 1)
    if "Anisotropy" in vol.inputs: vol.inputs["Anisotropy"].default_value = 0.5
    o_ = n.nodes.new("ShaderNodeOutputMaterial")
    L = n.links.new
    L(co.outputs["Position"], mp.inputs["Vector"]); L(mp.outputs["Vector"], nz.inputs["Vector"]); L(nz.outputs["Fac"], ramp.inputs["Fac"])
    L(co.outputs["Position"], sep.inputs[0])
    prof.inputs["From Min"].default_value = base; prof.inputs["From Max"].default_value = base + thick
    prof.inputs["To Min"].default_value = 0.0; prof.inputs["To Max"].default_value = 1.0
    L(sep.outputs["Z"], prof.inputs["Value"])
    gz.inputs[1].default_value = 0.5; L(prof.outputs["Result"], gz.inputs[0])            # 0 at the bottom and top, 0.5 in the middle
    L(ramp.outputs["Color"], mul.inputs[0]); L(gz.outputs[0], mul.inputs[1])
    L(mul.outputs[0], mul2.inputs[0]); L(mul2.outputs[0], vol.inputs["Density"])
    L(vol.outputs[0], o_.inputs["Volume"])
    o.data.materials.append(m)

deck("high", 8000, 600, HIGH, 2600, 0.00035, 3.5, 0.98)
deck("mid", 4000, 900, MID, 1800, 0.0012, 1.8, 0.92)
deck("low", 900, 1100, LOW, 900, 0.004, 1.3, 0.86)

# the ground: a dark field, so the horizon reads
bpy.ops.mesh.primitive_plane_add(size=200000, location=(0, 0, 0))
g = bpy.context.active_object; gm = bpy.data.materials.new("field"); gm.use_nodes = True
gm.node_tree.nodes["Principled BSDF"].inputs["Base Color"].default_value = (0.03, 0.05, 0.025, 1)
gm.node_tree.nodes["Principled BSDF"].inputs["Roughness"].default_value = 0.95
g.data.materials.append(gm)

cam = bpy.data.objects.new("cam", bpy.data.cameras.new("cam")); sc.collection.objects.link(cam); sc.camera = cam
cam.location = (0, 0, 1.7); cam.rotation_euler = (math.radians(99), 0, math.radians(AZ - 180 + 25))      # a little up, the sun off to one side
cam.data.lens = 18; cam.data.clip_end = 200000
bpy.ops.render.render(write_still=True)
print("wrote", OUT)
