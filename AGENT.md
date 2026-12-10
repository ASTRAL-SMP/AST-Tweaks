@CLAUDE.md

## PR 作成ルール

- PR タイトルに `[codex]` などのエージェント識別子を入れない。
- PR 本文は日本語で簡素に書く。
- `Summary`、`Changes`、`Validation` のような英語テンプレート見出しは使わない。
- 長い箇条書きや検証コマンド一覧は不要。何を追加・変更したかだけを短く書く。
- PR を作る前に必ず `git fetch origin` し、`origin/main` 最新を起点にしたブランチか確認する。
- ローカル `main` が `origin/main` より古い状態から feature ブランチを切らない。古い起点のブランチで作業した場合は、PR 作成前に `origin/main` へ rebase して余計な差分やコンフリクトを避ける。
