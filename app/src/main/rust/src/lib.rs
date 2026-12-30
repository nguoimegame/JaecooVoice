//! tinyasr behind the shape JaecooVoice needs: one whole utterance in, its text out.

#[cfg(target_os = "android")]
mod android;

use std::path::Path;
use std::sync::Mutex;
use tinyasr::{ContextGraph, DEFAULT_BEAM, Models, Transcription, Word};

/// Silence put around the utterance: the VAD misses speech that starts on the first sample
/// (https://github.com/dkaraush/tinyasr/issues/107).
const PAD: usize = tinyasr::SAMPLE_RATE as usize / 2;

/// The last hotword list and its graph: building it costs about as much as decoding a short command, and the
/// assistant sends the same list with every listen.
struct Hotwords {
    lang: String,
    phrases: Vec<String>,
    graph: Option<ContextGraph>,
}

pub struct Engine {
    models: Models,
    hotwords: Mutex<Option<Hotwords>>,
}

impl Engine {
    pub fn load(asr: &Path, vad: &Path, threads: usize) -> Result<Engine, String> {
        let mut models = Models::load_file(asr, vad).map_err(String::from)?;
        models.set_threads(threads.max(1));
        Ok(Engine { models, hotwords: Mutex::new(None) })
    }

    pub fn transcribe(&self, pcm: &[f32], lang: &str, hotwords: &[&str]) -> Result<String, String> {
        let mut audio = vec![0.0; pcm.len() + 2 * PAD];
        audio[PAD..PAD + pcm.len()].copy_from_slice(pcm);
        let mut t = Transcription::new(&self.models, lang, DEFAULT_BEAM)?;
        t.set_context_graph(self.graph(lang, hotwords)?);
        t.push(&audio);
        t.finish();
        Ok(join(&t.flatten().collect::<Vec<_>>()))
    }

    fn graph(&self, lang: &str, phrases: &[&str]) -> Result<Option<ContextGraph>, String> {
        if phrases.is_empty() {
            return Ok(None);
        }
        let mut cached = self.hotwords.lock().unwrap_or_else(|e| e.into_inner());
        if let Some(h) = cached.as_ref().filter(|h| h.lang == lang && h.phrases == phrases) {
            return Ok(h.graph.clone());
        }
        // 0: tinyasr's own bonus per hotword token.
        let graph = self.models.context_graph(lang, phrases, 0.0)?;
        *cached = Some(Hotwords { lang: lang.into(), phrases: phrases.iter().map(|p| p.to_string()).collect(), graph: graph.clone() });
        Ok(graph)
    }
}

fn join(words: &[Word]) -> String {
    let mut out = String::new();
    for word in words {
        if !out.is_empty() && !word.join {
            out.push(' ');
        }
        out.push_str(&word.text);
    }
    out
}

#[cfg(test)]
mod tests {
    use super::*;

    fn word(text: &str, join: bool) -> Word {
        Word { text: text.into(), start: 0.0, end: 0.0, join }
    }

    #[test]
    fn joins_words_with_spaces_unless_told_not_to() {
        assert_eq!(join(&[word("bật", false), word("điều", false), word("hòa", false)]), "bật điều hòa");
        assert_eq!(join(&[word("打", false), word("开", true)]), "打开");
        assert_eq!(join(&[]), "");
    }
}
