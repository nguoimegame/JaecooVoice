//! bench <model.tzf> <silero_vad.onnx> <lang> <threads> <hotwords.txt|-> <list of wavs>
//! Prints `<wav>\t<decode ms>\t<text>` per 16 kHz mono PCM16 wav (44-byte header).

use jaecoo_tinyasr::Engine;
use std::{fs, path::Path, time::Instant};

fn main() {
    let a: Vec<String> = std::env::args().skip(1).collect();
    let started = Instant::now();
    let engine = Engine::load(Path::new(&a[0]), Path::new(&a[1]), a[3].parse().unwrap()).unwrap();
    eprintln!("load {} ms", started.elapsed().as_millis());
    let words = if a[4] == "-" { String::new() } else { fs::read_to_string(&a[4]).unwrap() };
    let words: Vec<&str> = words.lines().filter(|l| !l.is_empty()).collect();
    for wav in fs::read_to_string(&a[5]).unwrap().lines() {
        let bytes = fs::read(wav).unwrap();
        let pcm: Vec<f32> = bytes[44..].chunks_exact(2).map(|b| i16::from_le_bytes([b[0], b[1]]) as f32 / 32768.0).collect();
        let t = Instant::now();
        let text = engine.transcribe(&pcm, &a[2], &words).unwrap();
        println!("{wav}\t{}\t{text}", t.elapsed().as_millis());
    }
}
