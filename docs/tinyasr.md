# tinyasr, bộ nhận dạng giọng nói

[tinyasr](https://github.com/dkaraush/tinyasr) (Apache-2.0, Rust) nhận dạng cho cả 29 ngôn ngữ từ 2026-12-30, thay sherpa-onnx (nay chỉ còn làm TTS). Chưa đo trên xe.

- Code: `app/src/main/rust` (crate + bản tinyasr chép vào `third_party`), JNI ở `TinyAsrEngine.kt`. Gradle tự chạy cargo.
- Model: `ModelCatalog`, tải từ Hugging Face, ghim theo commit và sha256.
- Máy còn model sherpa-onnx cũ (`LegacyModels`) thì dùng tiếp; `ModelUpgrade` tải model mới khi app chính gọi `warmUp` trên mạng không tính cước, xong thì xoá model cũ. Mạng tính cước (thường là 4G) thì không tự tải: xoá rồi tải lại model trong cài đặt.
- Chữ trả về có chữ hoa, dấu câu, chữ số, `%`, `°`.
- Model mới được nạp thử ngay sau khi tải; nạp không được thì bỏ nó và giữ model cũ.

## So với model cũ

FLEURS dev, 60 câu mỗi ngôn ngữ (id: 120), PC, không hotwords. Tỉ lệ sai từ; zh và th là sai ký tự.

| Ngôn ngữ | Model cũ | tinyasr |
|---|---|---|
| en | 59,1 % (nhiều câu ra vô nghĩa, chưa tìm nguyên nhân) | 7,8 % |
| ru | 5,9 % | 6,2 % |
| es | 4,4 % | 4,8 % |
| fr | 6,0 % | 7,3 % |
| zh | 7,9 % | 8,6 % |
| ar | 26,1 % | 10,0 % |
| pt | 15,3 % | 5,9 % |
| th | 21,2 % | 5,9 % |
| kk | 22,5 % | 9,3 % (1 câu ra rỗng) |
| id | 18,2 % | 4,5 % |
| vi | xem dưới | xem dưới |

Các ngôn ngữ thêm ngày 2026-12-30 (chưa từng có model cũ), cùng cách đo, 60 câu:

| Ngôn ngữ | Sai từ |
|---|---|
| it | 4,0 % |
| lv | 4,9 % |
| pl | 6,8 % |
| sk | 6,9 % (1 câu ra rỗng) |
| bg | 7,3 % |
| fi | 7,5 % |
| hr | 8,0 % |
| de | 8,2 % |
| cs | 8,7 % |
| lt | 8,7 % |
| ro | 8,8 % |
| el | 10,2 % |
| sv | 11,3 % |
| et | 11,4 % |
| nl | 12,5 % |
| sl | 13,0 % |
| hu | 14,0 % |
| da | 15,2 % |

Tiếng Ireland (`ga`) và Malta (`mt`) của JaecooApp không có model tinyasr.

60 câu là ít: chênh lệch khoảng 1 điểm ở ru, es, fr, zh chưa nói lên gì chắc chắn.

## Tiếng Việt, đo đầy đủ

Emulator Android 11 x86_64, 4 nhân (máy i7-13700), mỗi lượt một tiến trình, đo lần lượt. 2 luồng: 3 vòng; 1 và 4 luồng: 1 vòng.

Giải mã với 119 hotwords, ms, trung vị / p90:

| Âm thanh | sherpa 1 luồng | sherpa 2 luồng | sherpa 4 luồng | tinyasr 1 luồng | tinyasr 2 luồng | tinyasr 4 luồng |
|---|---|---|---|---|---|---|
| Lệnh giọng máy, ~0,8 s | 16 / 24 | 16 / 30 | 31 / 58 | 145 / 189 | 120 / 226 | 99 / 143 |
| Giọng thật 2 s | 34 / 35 | 29 / 42 | 50 / 79 | 184 / 186 | 204 / 281 | 126 / 157 |
| Giọng thật 5 s | 73 / 93 | 58 / 90 | 109 / 184 | 349 / 401 | 344 / 431 | 229 / 317 |
| Giọng thật 10 s | 156 / 181 | 119 / 171 | 166 / 209 | 608 / 678 | 480 / 669 | 380 / 518 |

Số nhiều luồng của tinyasr dao động mạnh trên emulator (2 luồng, 10 s, không hotwords: 611 ms, chậm hơn cả khi có hotwords), nên chưa kết luận được số luồng tốt nhất.

| 2 luồng, 3 vòng | sherpa-onnx | tinyasr |
|---|---|---|
| Nạp model | 1284–1415 ms | 143–241 ms |
| CPU mỗi lệnh ngắn, có hotwords | 53 ms | 210 ms |
| RAM tăng ngay sau khi nạp (PSS) | 133 MB | 56 MB |
| RAM tăng sau khi giải mã cả bộ (PSS) | 268 MB | 39 MB |
| RAM tăng cao nhất (VmHWM) | 267–269 MB | 74–78 MB |
| RAM còn giữ sau khi thả engine (PSS) | 106 MB | 0 MB |

WER trên toàn bộ 317 câu FLEURS dev không có chữ số (3634 s), PC, không hotwords; khoảng tin cậy 95 % của hiệu bằng bootstrap theo câu:

| | sherpa-onnx | tinyasr | Hiệu |
|---|---|---|---|
| Sạch | 4,99 % | 5,46 % | +0,47 (−0,15 … +1,08) |
| Ồn giả lập SNR 10 dB | 5,41 % | 6,02 % | +0,60 (+0,08 … +1,15) |
| Ồn giả lập SNR 0 dB | 8,72 % | 9,71 % | +0,98 (+0,29 … +1,67) |

85 lệnh giọng máy, 119 hotwords, đúng cả câu: sherpa-onnx 44, tinyasr 46.

## Khác bản gốc

Xem `app/src/main/rust/third_party/README.md`: nhận tới 500 hotwords thay vì 64, và dùng lại được đồ thị hotwords giữa các lượt nghe. `src/lib.rs` thêm 0,5 s im lặng ở hai đầu để tránh [lỗi mất chữ đầu câu](https://github.com/dkaraush/tinyasr/issues/107).

## Kiểm giọng đọc

`CatalogVoicesTest` cài giọng ở `/data/local/tmp/<id>.tar.bz2`, đọc các câu trong `say_<ngôn ngữ>.txt` rồi nhận dạng lại bằng tinyasr, ghi cả hai ra logcat (tag `CatalogVoices`). Ngày 2026-12-30, 18 giọng thêm mới đều nghe lại đúng gần hết, kể cả số.

- `bg`, `et`, `hr`, `lt` dùng giọng VITS Common Voice, không có chữ số trong bộ ký tự: `NumberWords` viết số thành chữ trước (`TtsModel.spellNumbers`).
- `lt` không dùng giọng Piper: hai giọng Piper tiếng Litva cần bộ phiên âm riêng, không phải espeak-ng.

## Chạy lại

1. `./gradlew assembleDebug assembleDebugAndroidTest`, cài hai APK.
2. Chép vào `files/compare/` của app (qua `/data/local/tmp` và `run-as`): `silero_vad.onnx`, `<ngôn ngữ>.tzf` (giải nén từ `models/` của tinyasr), `hotwords.txt` (mỗi dòng một cụm, chỉ dùng cho `vi`), và WAV 16 kHz mono PCM16 trong `wav-<ngôn ngữ>/`.
3. Để chạy `#b_measuresSherpa`: model sherpa-onnx cũ của ngôn ngữ đó phải còn trong app.
4. Chạy từng hàm, mỗi hàm một tiến trình:
   `adb shell am instrument -w -e language vi -e class com.example.jaecoovoice.engine.EngineComparisonTest#b_measuresTinyAsr com.example.jaecoovoice.test/androidx.test.runner.AndroidJUnitRunner`
   (và `#b_measuresSherpa`).
5. Đọc `files/compare/results-<ngôn ngữ>-<engine>-<số luồng>.tsv`: engine, số hotwords, file, độ dài ms, giải mã ms, CPU ms, chữ ra. RAM và thời gian nạp ở logcat, tag `EngineComparison`. Số luồng: thêm `-e threads 4` (mặc định 2).

Thu câu nói thật trên xe: `adb shell run-as com.example.jaecoovoice touch files/save_wav`, nói lệnh, rồi lấy WAV ở `files/wav/`.
