# 更新日志

发布时优先使用本文件中的版本小节，匹配顺序：

1. tag 全名，例如 `## v1.5.6+1.21.1`
2. 去掉前导 `v` 的 tag，例如 `## 1.5.6+1.21.1`
3. gradle.properties 里的 `mod_version`，例如 `## 1.5.6`

没有匹配的小节时，回退为按 git 提交自动生成（feat/fix/refactor/... 分组）。
小节内容会同时作为 GitHub Release、Modrinth、CurseForge 的更新日志，
本机 `scripts/upload-release.ps1` 也优先读取这里。

## 1.5.6

- 补上赤毒工作台（riven_workbench）的合成配方
