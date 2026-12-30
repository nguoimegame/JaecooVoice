# tinyasr (vendored)

https://github.com/dkaraush/tinyasr @ `c2e03f26442ab2e4b9e14c3919a85eede2f86d84` (2026-12-29), Apache-2.0.
Only `src/`, `Cargo.toml` and `LICENSE`: the upstream repository carries 1.2 GB of models.

Changes: `src/context.rs` takes up to 500 explicit phrases instead of 64 (`MAX_EXPLICIT_PHRASES`);
`Models::context_graph` and `Transcription::set_context_graph` let one hotword graph serve many utterances;
`readme` and `include` removed from `Cargo.toml`.
