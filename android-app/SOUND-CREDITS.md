# 声音素材、授权与示范曲来源

本页统一记录提示音采样、长按彩蛋音源及钢琴示范曲的谱本。改声触用[界面设计模板](../docs/design/README.md#界面设计模板)，交互触发与节流见[设计手册](../docs/design/手势动效与反馈.md#声音与触觉)，这里不维护功能排期。

## 提示音与滑动音阶

来源：[FreePats Upright Piano KW](https://freepats.zenvoid.org/Piano/acoustic-grand-piano.html#UprightKW)，2022-02-21，[CC0 1.0](https://creativecommons.org/publicdomain/zero/1.0/)。Gonzalo、Roberto 录制的 Kawai 立式钢琴，使用 SFZ+FLAC 低力度单键采样，转单声道并调整音高、频段、音量、衰减，再混合为独立提示音。下表 MIDI 为同时发声的音高；延音使用相同录音自然衰减，文件附 _sustain。

| 文件 | MIDI 音高 | 短音 / 延音时长 |
|---|---|---|
| kit_right.wav | [64, 67, 72] | 0.68 s / 1.55 s |
| kit_wrong.wav | [62, 64] | 0.34 s / 0.5 s |
| kit_finish.wav | [60, 67, 71, 76] | 1.05 s / 2.25 s |
| kit_open.wav | [67, 71] | 0.29 s / 0.62 s |
| kit_back.wav | [60] | 0.23 s / 0.49 s |
| kit_panel.wav | [65, 69] | 0.26 s / 0.56 s |
| kit_close.wav | [57] | 0.2 s / 0.43 s |
| kit_start.wav | [60, 64, 67] | 0.43 s / 0.92 s |
| kit_select.wav | [71] | 0.18 s / 0.32 s |
| kit_deselect.wav | [62] | 0.17 s / 0.3 s |
| kit_star.wav | [67, 72, 76] | 0.44 s / 0.95 s |
| kit_unstar.wav | [57, 60] | 0.27 s / 0.58 s |
| kit_expand.wav | [64, 69] | 0.27 s / 0.58 s |
| kit_collapse.wav | [59] | 0.22 s / 0.47 s |
| kit_nav.wav | [60, 67] | 0.36 s / 0.77 s |
| kit_save.wav | [64, 71] | 0.36 s / 0.77 s |
| kit_switch.wav | [69] | 0.31 s / 0.67 s |
| kit_off.wav | [65] | 0.25 s / 0.54 s |
| kit_tick.wav | [64] | 0.16 s / 0.23 s |
| kit_snap.wav | [67] | 0.24 s / 0.52 s |
| kit_limit.wav | [55] | 0.26 s / 0.36 s |
| kit_hold.wav | [62, 69] | 0.43 s / 0.92 s |
| kit_sheet.wav | [62, 67] | 0.34 s / 0.73 s |
| kit_pop.wav | [72] | 0.28 s / 0.6 s |
| kit_charge.wav | [65, 72] | 0.45 s / 0.97 s |
| kit_celebrate.wav | [65, 69, 72, 79] | 0.86 s / 1.85 s |

scale_a3/a4/a5 来自同套 A3/A4/A5 轻弹 vl、重弹 vh，制作刻度、吸附及吸附延音；播放按最近采样键移调。

## 橙子雨长按彩蛋

orange_canon.m4a 使用用户提供的七张《D大调卡农》钢琴谱截图转录为 MIDI，按谱面音高、4/4 拍、每分钟 72 拍制作。部分内声部、装饰音和末段连音做了简化。未独立核实谱面改编版本的授权。

钢琴采样来自 [FreePats YDP Grand Piano](https://freepats.zenvoid.org/Piano/acoustic-grand-piano.html#YamahaDisklavierPro)（2016-08-04）。Dr. Mikhail Krishtal 和 Zenph Studios 团队为 OLPC 录制的 Yamaha Disklavier Pro 单键采样，Roberto（roberto@zenvoid.org）为 FreePats 制作音色库，采用 [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/) 许可。此次对采样做了移调、力度映射、包络和声像调整，缩短低音拖尾并衰减低音声部 280 Hz 附近的共鸣，原始单键采样率 44.1 kHz，重新渲染并编码为 96 kHz 双声道 AAC-LC，目标码率 96 kbps。

## 橙子钢琴经典主题

3.36.000 引入以下六段主题。来源按既有记录为公版历史谱本，链接是作品目录，版本栏指定旧谱；未采用现代录音、网络 MIDI 或现代校订谱。后续版本沿用，文档整理不变更音乐。

| 示范 | 主题来源 | 历史谱本 |
|---|---|---|
| 新世界 · 广板 | 德沃夏克 [第九交响曲 Op.95](https://imslp.org/wiki/Symphony_No.9,_Op.95_%28Dvo%C5%99%C3%A1k,_Anton%C3%ADn%29) 第二乐章 | 柏林 N. Simrock，1894 年初版，版号 10139 |
| 欢乐颂 | 贝多芬 [第九交响曲 Op.125](https://imslp.org/wiki/Symphony_No.9,_Op.125_%28Beethoven,_Ludwig_van%29) 第四乐章 | 美因茨 Schott，约 1826 年初版，版号 2322 |
| 小星星变奏曲 | 莫扎特 [十二首变奏曲 K.265/300e](https://imslp.org/wiki/12_Variations_on_%27Ah,_vous_dirai-je_maman%27,_K.265/300e_%28Mozart,_Wolfgang_Amadeus%29) 主题 | 约 1780 至 1782 年作曲家手稿 |
| 晨景 | 格里格 [培尔·金特第一组曲 Op.46](https://imslp.org/wiki/Peer_Gynt_Suite_No.1,_Op.46_%28Grieg,_Edvard%29) 第一首 | 莱比锡 Peters，约 1888 年初版，版号 7188 |
| 山魔王的宫殿 | 格里格 [培尔·金特第一组曲 Op.46](https://imslp.org/wiki/Peer_Gynt_Suite_No.1,_Op.46_%28Grieg,_Edvard%29) 第四首 | 同上 |
| 第 40 交响曲 | 莫扎特 [G 小调交响曲 K.550](https://imslp.org/wiki/Symphony_No.40_in_G_minor,_K.550_%28Mozart,_Wolfgang_Amadeus%29) 第一乐章 | 莱比锡 Breitkopf & Härtel，1880 年《莫扎特作品全集》第八辑，版号 W.A.M. 550 |

每段只保留主旋律的短句，以 C 为主音重新安排音级、节奏和音区。五声、六声音阶会按键位简化旋律走向。同一主题在不同调式下可能共享相同的音，因为短句未必涉及全部变化音。推荐仅用于比较音色和调式，不代表原作属于所选传统调式。

应用直接按音级播放。桌面检查程序 PianoThemeCheck 传入 --events 可输出同一份演奏事件，每行依次为调式、曲名及音高与毫秒时值。
