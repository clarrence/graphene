# 055 Qwen on the Shard: which model, which settings (21 to 22 Dec 2026)

Reached only through Ollama 0.40.25 at `192.168.0.86:11434`, no login, nothing installed or changed on the PC. **Measured** = we ran it, three runs each, one model at a time. **Read** = from web pages (read 21 Dec 2026 by a helper, partly from snippets). **Guess** = ours. `qwen4:35b-a3b` is not on the Shard; `qwen3.6:35b-a3b` is, and was tested.

## Recommendation

**Use `qwen3.5:9b` for nearly everything.** It is 6 GB, entirely on the card, about 107 tokens a second, and the only model that spotted the overlapping words in a screenshot (3 of 3). Reach for `qwen3-coder:30b` when two documents must be compared, and `qwen3.6:35b-a3b` for bulk first drafts. Leave the 27b models alone: 13 to 20 tokens a second for no better answers. The helper `shard/aerogel/ask2.py JOB` does this for you.

## Which model for which job

| Job | Model | Settings (all `think:false`, `keep_alive:"10m"`) | Measured result |
|---|---|---|---|
| chat, summary | `qwen3.5:9b` | `num_ctx` 8192 (12288 for a 3,000-word text), `num_predict` 800 to 1200, temp 0.3 to 0.7 | Summary 3/3 right. 107 tok/s |
| screenshot reading | `qwen3.5:9b` | `num_ctx` 8192, `num_predict` 3000, image 1280 wide | Overlap found 3/3. Others: 4b 1/3, every other model 0/3. "No overlap" on a clean screen: 3/3 for all but 4b and qwen3-vl |
| small method to a spec | `qwen3:14b` | temp 0, `num_ctx` 8192, `num_predict` 1500 | Compiles and gives the right numbers 3/3 (8/8 at every temperature). 70 tok/s, 11 GB, all on card |
| big code | `qwen3-coder:30b` | `num_ctx` 16384 | Java 3/3. 88 tok/s, 20 GB, 73% on card |
| two documents compared | `qwen3-coder:30b` | `num_ctx` 16384, `num_predict` 2500, temp 0.3 | 2 of 3 right, the best result; see below |
| bulk drafts | `qwen3.6:35b-a3b` | `num_ctx` 16384, **no `num_gpu`** | 84 to 120 tok/s, 22 GB, 61% on card. Java 2/3 |
| labels, one-liners | `qwen3.5:4b` | `num_ctx` 4096, `num_predict` 400 | 170 tok/s. Java 0/3, so not for code |
| JSON | `qwen3.5:9b` | `"format":"json"`, temp 0.2 | Valid 5/5 plain, `json` and schema, on 4b, 9b, 14b and 3.6 |

How the right/wrong was judged: Java was compiled with JDK 17 and checked against six values. Summary = exactly five sentences naming three of the document's topics. Screenshot = said "overlap" and named the Sirius card's words. Comparison = found at least three of four known clashes without calling the spring formula a clash. The comparison scorer is keyword-based and crude; the rest is strict.

## What we learned

**Measured**
- **Comparison is the weak job.** Documents A and B write the same spring maths two ways (`cos` with a shift, and `sin`). Every model except `qwen3-coder:30b` listed it as a clash, 3 of 3 times for most. Thinking on made it worse: 8,000 tokens of thinking and no answer in 8 of 9 runs. Treat any answer as a first draft.
- **Thinking costs 10 to 40 times the tokens** (java on 9b: 89 tokens off, 1,049 on). Keep it off. The vision model `qwen3-vl:8b` thinks anyway and returned nothing in 5 of 15 runs at 2,500 to 3,500 tokens.
- **Context cliffs.** `qwen3:14b` is 100% on the card up to `num_ctx` 32768 (14 GB) at 65 tok/s, then at 40960 only 87% fits and speed halves to 33. `qwen3.6:35b-a3b` slows gently: 84 tok/s at 8192, 73 at 131072. `qwen3-coder:30b` falls from 84 to 54 by 65536.
- **Do not set `num_gpu`.** Left alone, Ollama splits the 35b model well: 87 tok/s. `num_gpu` 99 gave 17.5, 24 gave 43, 8 gave 28. The 27b: default 13.6, 99 gave a 48 s wait for the first word, 30 gave 6.
- **Parallel requests do not help.** Two or four at once ran one after another: total 70 tok/s (14b) and 107 (9b), the same as one. Waits for the later ones grew.
- **Temperature:** `qwen3.5:9b` wrote correct Java 8/8 at temp 0, 7/8 at 0.3, 5/8 at 0.7 and 1.0. `qwen3:14b` was 8/8 everywhere.
- **Loading** takes 6 s (9b) to 17 s (35b). `keep_alive` 10 m avoids it between jobs. Repeated identical prompts reuse the cache, so only the first run's time to first word is honest: 0.5 s (4b) to 4.9 s (27b) for a 5,500-token document.
- Our first pass of `qwen3-coder:30b` and `qwen3.6:35b-a3b` showed 12 to 20 s reloads on every run, as if another chat was using the Shard. Repeated; those numbers are from the clean repeat.

**Read, not run**
- Ollama (since v0.30, 13 May 2026, per one third-party blog) passes GGUF models to llama.cpp, which auto-places MoE experts in RAM. Our `num_gpu` results agree: setting it spoils that.
- llama.cpp's `--n-cpu-moe`, `-ot "exps=CPU"`, flash attention and KV-cache type are **not** reachable through the API. `OLLAMA_FLASH_ATTENTION`, `OLLAMA_KV_CACHE_TYPE`, `OLLAMA_NUM_PARALLEL` and `OLLAMA_MAX_LOADED_MODELS` are server settings: **they need a login to the PC.** Per-request, the API has `num_ctx`, `num_batch`, `num_gpu`, `num_thread`, `keep_alive`, `format` and the sampler options.
- Qwen's card for 3.6-35B-A3B (Apr 2026) says: non-thinking temp 0.7, top_p 0.8, top_k 20. Unsloth differs on thinking values. We tested temperature only.

**Not tested:** `num_batch`, KV quantisation, `qwen3.5:27b` with a smaller context, fresh-eyes vision on other screenshots.

## Several chats at once (added 22 Dec, for `ask2.py` and `portal.py`)

Job names are fixed: `chat`, `summary`, `json`, `vision`, `code`, `code-big`, `compare`, `draft`, `tiny`. Change a job's model or settings, never its name.

**Measured**
- **Ollama queues.** Two and four requests at once ran one after another: the total stayed at one stream's speed (70 tok/s for 14b, 107 for 9b) and later callers waited 3 to 13 s more. Nothing sped up.
- **A model swap costs seconds, every time.** With other chats on the Shard, seven back-to-back tiny requests across 4b, 9b and 14b each paid a load of 5 to 29 s, even when the same model had just been used (it had been unloaded in between). Alone, a 9b answer is 1 to 2 s.
- **Only models that fit together stay loaded.** 4b plus 14b were loaded at once; 9b plus 14b were not (17 GB on a 16 GB card).

**What `ask2.py` now does:** for `chat`, `summary`, `json`, `tiny` and `code`, if the job's own model is not loaded but an equivalent one is (9b for 14b, 14b for 9b, 9b for 4b, coder:30b for 14b), it uses that one and says so on stderr. This saves a swap and costs a little speed or quality. `ASK2_NO_PREFER=1` turns it off. `vision`, `compare` and `draft` never swap, since only one model suits them.

**Advice for the portal (guess)**
- Keep calls short; a 9b chat answer holds the card for 1 to 2 s, a 3.6 draft for 20 s or more.
- Do not run `draft` or `compare` while another chat is mid-batch: the big model evicts the small ones and everyone pays 10 to 30 s.
- Send a batch of the same job together so the model stays loaded.

## Judging the swarm in `portal.py` (22 Dec)

**Are 9b, 14b and 35b-a3b the right three, with the 35b as judge? Yes, with the order kept.** Reasons, measured unless marked:
- **Swap cost.** Loads were 4 to 5 s (9b, 14b) and 10 to 17 s (35b). Small to big with the judge last means the judge is already loaded when the answers are in. A full swarm call took 50 s on a short prompt. The reverse order would pay for the big model twice.
- **Different generations disagree usefully** (3.5, 3, 3.6). Same-family models would repeat each other's mistakes (guess).
- **The 35b is the fastest big model** (84 to 120 tok/s, 22 GB, 61% on the card). The 27b would take about 13 tok/s and cost minutes.
- **The judge is unproven.** The 35b scored 0 of 3 on the document comparison and 2 of 3 on Java, and `qwen3-coder:30b` beat it on comparison. So the 35b is a good *merger* but not a certified *checker*: a person still checks.
- **Found in a test:** on a question all three answered "no", the judge still wrote disagreements, and said it trusted its own model more. Fixed in the prompt ("none" if they agree; do not favour your own model). Unretested.

**Changes made to `portal.py`:** a failed or empty judge no longer crashes or returns nothing (the raw answers come back, labelled); `PORTAL_SWARM` can set the trio (last is the judge).

**Changes made to `ask2.py`:** every job now uses `num_ctx` 16384. **Measured: a different `num_ctx` on the same loaded model forces a reload** (4 s for 9b), so mixed sizes made chats pay swaps for nothing. The 14b at 16384 is 11.7 GB, still all on the card, same speed. This replaces the smaller `num_ctx` values in the table above.

**For "use as much as it safely can":** the Shard handles one request at a time, so a slow queue of long jobs is safe for it. Safe limits we saw: keep one big model loaded at a time, `num_predict` at most 3000, no thinking, and never `num_gpu`. An overnight batch of one job type, one model, is the best use (no swaps). Heat and the Shard's nine unexplained shutdowns are unmeasured: watch for it going quiet.
