# H96 Max X3 at £54.59: research, 21 Dec 2026

**Verdict: do not buy this one.** It is the same class of chip as your stick, not a step up, and the price is only fair, not a deal.
**Instead:** for the stick being full, plug a USB drive into it first (nothing to buy that is not already cheap). If you want a second box, a Xiaomi TV Box S 2nd gen (about £55-58, certified, but probably locked) or a used Chromecast with Google TV 4K (lottery on unlocking). Nothing at £25-80 is a proven "unlockable, flashable" box.

Research only. Nothing bought or downloaded. Helpers (Sonnet) read search results; I rechecked the two claims that decide the verdict. Most pages were read as search snippets, so confidence is low to medium throughout.

## Verified (a source says it, I saw the source)
- **Chip:** S905X3, announced 12 Apr 2019. 4x Cortex-A55 up to 1.91 GHz, Mali-G31 MP2. Your MT8696 is 4x A55 at 1.7 GHz, so about 10% more clock, same cores. [CNX 2019](https://www.cnx-software.com/2019/04/12/amlogic-s905x3-specifications-block-diagram/), [CNX X3 vs X4, Dec 2020](https://www.cnx-software.com/2020/12/28/amlogic-s905x3-vs-s905x4-features-comparisons/)
- **Video:** H.265 and VP9 4K decode, HDR10/HDR10+. **No AV1** (only the S905X4 adds it). The spec sheet lists an H.264/H.265 hardware encoder up to 1080p60; I did not confirm Android exposes it. Same CNX pages.
- **Stock Android 9, Widevine L3** on a 2020 review (no Netflix HD). [TechXReviews](https://techxreviews.com/h96-max-x3-smart-tv-box-review/)
- **Open:** CoreELEC added the X3 on 10 Jun 2021 (a "locked bootloader" scare was a wrong dtb). Armbian has community threads and a 2024 device tree. Flashing is by toothpick in the AV jack plus Amlogic USB Burning Tool, or multiboot from SD/USB. [CoreELEC thread](https://discourse.coreelec.org/t/h96-max-x3-bootloader/15968), [Armbian](https://forum.armbian.com/topic/32488-h96-max-x3-armbian-install)
- **Chromecast 4K unlock:** only older firmware can be unlocked; the Dec 2023 update added anti-rollback, so a used unit may be shut for good. LineageOS 21/22.1/22.2 officially support it. [9to5Google](https://9to5google.com/2023/12/06/chromecast-google-tv-exploit-bypass-android-verified-boot/), [LineageOS](https://wiki.lineageos.org/devices/sabrina/)
- **Trust:** BadBox 2.0 and Vo1d are real (FBI PSA 5 Jun 2025, [ic3.gov](https://www.ic3.gov/psa/2025/psa250605)). I found no H96 Max X3 on those lists. Bitsight's 2026 "Fuyao" ad-fraud report says apps came preinstalled on some H96 boxes, mostly older V11 ([Hackread](https://hackread.com/h96-android-tv-boxes-ad-fraud-residential-proxies/)). A fake H96 Max X4 exists ([androidpctv](https://androidpctv.com/h96-max-x4-fake-s905x4/)).

## Could not verify
- Whether the X3's stock userspace is 32 or 64-bit; whether 2026 CoreELEC/Armbian builds still work; Slimbox status.
- Any current AliExpress, eBay UK or Amazon UK price for the 4/64 or 4/128 X3. Whether "53% off £118.67" is real (almost certainly an inflated list price, but unproven).
- Whether "Official Store (Trader)" sellers ship used units (no reports found; the one review says this one did). The 90-day return claim: no source; UK sources say 14 days for EU-warehouse items.
- The Chip comparison with RK3518, H618, S905X5, S928X: not searched.

## Price
- 2020-22 street price of the 4/64 was about $41. An eBay UK "Vontar X3" (same chip, rebadged) 4/128 is £69.99 ([listing](https://www.ebay.com/itm/143688139126)). So £54.59 is fair, below that, but you would be buying a 2019 chip at a 2026 price.
- A used unit with wear, and a 3.0 review average, point to risk the discount does not cover.

## What it would and would not fix
- Fixes: storage (128 GB), Ethernet, probably 64-bit userspace, a hardware encoder on paper.
- Does not fix: a slow Canvas launcher (A55 and Mali-G31 are no faster than your stick in any way you would see), AV1, Widevine L1, heat (unmeasured), trust.

## Compared
| Option | Cost (UK) | Open? | Fit |
|---|---|---|---|
| H96 Max X3 4/128 | £54.59 | CoreELEC/Armbian by toothpick; stock firmware unknown | Old chip, trust risk |
| Xiaomi TV Box S 2nd gen | £55-58 ([PriceSpy](https://pricespy.co.uk/product.php?p=11183978)) | Likely locked (unverified) | Certified, Widevine L1, AV1 likely; not flashable |
| Chromecast GTV 4K, used | £50-100 | Lineage if old firmware | Same S905X3 chip; unlock is luck |
| Homatics Box R 4K Plus | £89-111 | Small brand, CoreELEC boots from SD | Over budget, S905X4 |
| Nvidia Shield TV 2019, used | £185-230 | Bootloader unlock, but discontinued ([9to5Google](https://9to5google.com/2026/07/08/nvidia-shield-tv-2019-appears-to-have-been-quietly-discontinued-maybe/)) | Best machine, far over budget |

## On arrival, if you buy anyway
Compare `cat /proc/meminfo` and `df` with the listing, check the chip with an app such as CPU-Z, run a full-drive write test, and keep it off your network until checked. These steps are my suggestion, not from a tested source.
