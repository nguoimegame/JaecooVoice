//! JNI of `com.example.jaecoovoice.engine.TinyAsrNative`.

use crate::Engine;
use jni::JNIEnv;
use jni::objects::{JClass, JFloatArray, JObjectArray, JString};
use jni::sys::{jint, jlong, jstring};
use std::panic::{AssertUnwindSafe, catch_unwind};
use std::path::PathBuf;

/// Runs `f`; an error or a panic becomes an `IllegalStateException` and `fallback` is returned.
fn guarded<T>(env: &mut JNIEnv, fallback: T, f: impl FnOnce(&mut JNIEnv) -> Result<T, String>) -> T {
    let error = match catch_unwind(AssertUnwindSafe(|| f(env))) {
        Ok(Ok(value)) => return value,
        Ok(Err(e)) => e,
        Err(_) => "tinyasr panicked".into(),
    };
    if !env.exception_check().unwrap_or(false) {
        let _ = env.throw_new("java/lang/IllegalStateException", error);
    }
    fallback
}

fn string(env: &mut JNIEnv, s: &JString) -> Result<String, String> {
    env.get_string(s).map(Into::into).map_err(|e| e.to_string())
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_example_jaecoovoice_engine_TinyAsrNative_nativeLoad(
    mut env: JNIEnv, _: JClass, asr: JString, vad: JString, threads: jint,
) -> jlong {
    guarded(&mut env, 0, |env| {
        let (asr, vad) = (string(env, &asr)?, string(env, &vad)?);
        let engine = Engine::load(&PathBuf::from(asr), &PathBuf::from(vad), threads.max(1) as usize)?;
        Ok(Box::into_raw(Box::new(engine)) as jlong)
    })
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_example_jaecoovoice_engine_TinyAsrNative_nativeTranscribe(
    mut env: JNIEnv, _: JClass, handle: jlong, samples: JFloatArray, lang: JString, hotwords: JObjectArray,
) -> jstring {
    guarded(&mut env, std::ptr::null_mut(), |env| {
        // SAFETY: TinyAsrEngine only passes a handle from nativeLoad that it has not released, under its lock.
        let engine = unsafe { (handle as *const Engine).as_ref() }.ok_or("engine released")?;
        let n = env.get_array_length(&samples).map_err(|e| e.to_string())?;
        let mut pcm = vec![0f32; n as usize];
        env.get_float_array_region(&samples, 0, &mut pcm).map_err(|e| e.to_string())?;
        let lang = string(env, &lang)?;
        let count = env.get_array_length(&hotwords).map_err(|e| e.to_string())?;
        let mut phrases = Vec::with_capacity(count as usize);
        for i in 0..count {
            // auto_local: hundreds of phrases must not pile up in the local reference table.
            let item = env.get_object_array_element(&hotwords, i).map_err(|e| e.to_string())?;
            let item = env.auto_local(JString::from(item));
            phrases.push(string(env, &item)?);
        }
        let phrases: Vec<&str> = phrases.iter().map(String::as_str).collect();
        let text = engine.transcribe(&pcm, &lang, &phrases)?;
        env.new_string(text).map(|s| s.into_raw()).map_err(|e| e.to_string())
    })
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_example_jaecoovoice_engine_TinyAsrNative_nativeRelease(_: JNIEnv, _: JClass, handle: jlong) {
    if handle != 0 {
        // SAFETY: made by nativeLoad; TinyAsrEngine clears its handle before calling this, once.
        drop(unsafe { Box::from_raw(handle as *mut Engine) });
    }
}
