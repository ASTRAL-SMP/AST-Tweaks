# AST-Tweaks

Minecraft 1.19.4 / 1.20.1 / 1.21.1 / 1.21.4 / 1.21.11 / 26.1 / 26.2 / 26.3 / 26.4 向けのクライアントサイド Fabric Mod。Cloth Config ベースの設定システムと独自の KeyCombo キーバインドシステムを採用し、複数の便利機能を提供します。
1 つのブランチ・1 つのソースツリーから Stonecutter で全バージョンの jar をビルドします（詳細は「マルチバージョン（Stonecutter）」）。

## プロジェクト概要

- **パッケージ名**: `com.astral.asttweaks`
- **Minecraft**: 1.19.4, 1.20.1, 1.21.1, 1.21.4, 1.21.11, 26.1.2, 26.2, 26.3, 26.4.1（`settings.gradle.kts` の `versions(...)`）
- **マッピング**: 全バージョン Mojang 名（26.1 以降は難読化なしのため Loom の非リマップ変種を使う）
- **Java**: Gradle は JDK 25 で動かす。1.19.4 / 1.20.1 は `--release 17`、1.21.x は `--release 21`、26.x は `--release 25` でコンパイル
- **Mod Version**: `stonecutter.properties.toml` の `mod.version`（jar 名は `ast-tweaks-<mod.version>+mc<MC>.jar`）
- **設定基盤**: Cloth Config + 独自 Gson JSON 設定
- **ライセンス**: Apache-2.0

## ビルド方法

Gradle は JDK 25 で実行する（26.x のコンパイルに必要。この環境では `JAVA_HOME=/nix/store/6mjvrmphia72izv1qpm04j5fkvpqjbhy-openjdk-25.0.4.1+1`）。

```bash
# 全バージョンをビルドして build/libs/ に集める
./gradlew chiseledBuild

# 1 バージョンだけビルド / 起動（run/<version>/ を使う）
./gradlew :26.1.2:build
./gradlew :1.19.4:runClient

# 全 Mixin を強制適用して検証する（起動ログに "Mixin audit finished" が出る）
./gradlew :26.3:runClient -PmixinAudit

# IDE で見るバージョンを切り替える（src/main/java の、名前だけ違うシンボルが書き換わる）
./gradlew "Set active project to 1.20.1"
./gradlew "Reset active project"   # コミット前に vcsVersion（26.1.2）へ戻す
```

ビルド成果物は `build/libs/` に全バージョン分、`versions/<version>/build/libs/` に各バージョン分が生成されます。
`versions/` 配下は Stonecutter が生成するもので、コミットしません。

## 機能一覧

| # | 機能 | 概要 |
|---|------|------|
| 1 | Scoreboard | スコアボード拡張（ページング、位置・色・スケールカスタマイズ、ランク表示） |
| 2 | Auto Eat | 自動食事（空腹閾値設定、ブラックリスト、食事中断対応） |
| 3 | Auto Move | 自動移動（方向選択、入力Mixinで制御） |
| 4 | Auto Totem | トーテム自動補充 |
| 5 | Auto Repair | 経験値ボトルによる高速修繕（対象アイテム・スロット指定） |
| 6 | Entity Culling | エンティティ描画制御（アーマースタンド・落下ブロック・アイテム等） |
| 7 | Lava Highlight | 溶岩ハイライト（源流/流水別色設定、Sodium対応） |
| 8 | Notepad | ゲーム内メモ帳 |
| 9 | Mass Grindstone | 一括エンチャント除去 |
| 10 | Bone Meal Filter | 骨粉使用制限（ホワイトリスト） |
| 11 | Inventory Sort | インベントリソート（モード・対象選択、除外スロット設定） |
| 12 | Update Checker | Modrinth経由アップデート確認（通知機能付き） |
| 13 | Mouse Sensitivity | マウス感度カスタマイズ |
| 14 | Silk Touch Switch | シルクタッチツール自動切り替え（ブロックリスト指定） |
| 15 | Auto Drop | インベントリ開封時に保護対象外アイテムを全ドロップ（アーマー常時保護、スロット/アイテム個別除外） |
| 16 | Villager Link | 範囲内の村人と職業ブロックを線で表示（職業ヒューリスティック判定、壁越し表示・色・範囲設定） |
| 17 | Pick Protect | バニラのピックブロック（中クリック/TAB等）で指定ホットバースロットを保護（ホワイトリスト式） |
| 18 | Portal Protect | ネザーポータルの破壊につながる向き（軸方向・上下）の隣接設置のみキャンセル。薄い方向（前後）はサプレス用レール等の設置可（スライス加工ポータルの保護） |
| 19 | Block Entity Culling | 指定したブロックエンティティタイプの BlockEntityRenderer 描画を完全に抑制。チェスト・シュルカー・エンダーチェスト等は単体ブロック（板材／黒曜石／羊毛）で代替表示 |
| 20 | Villager Protect | 村人（任意で行商人・アイアンゴーレム）への攻撃をクライアント側でキャンセル。スニークで一時解除可 |
| 21 | Villager Trade Highlight | 村人の取引可否を村人本体の色付けで表示（緑=取引可、黄=取引可だが値上がり、赤=取引不可）。モデル自体に色を付けるため壁越しには見えない。ItemScrollerお気に入り＋セッション中に取引した項目が分かる村人はその取引だけで判定（TweakerMoreのautoVillagerTradeFavorites対応）。TweakerMoreのServerDataSyncer（要OP Lv2）があれば画面を開かなくても在庫を自動同期 |
| 22 | Star Prompt | 使い始めて 1 日後からタイトル画面で GitHub のスターをお願いする画面を出す。GitHub Device Flow でログインし、`GET /user/starred/{owner}/{repo}` でスター済みを確認できたら以後表示しない（未確認なら 7 日ごと）。トークンはメモリにだけ持ち、保存するのは確認済みフラグだけ。`GitHubStarClient.CLIENT_ID` が空のときはボタンでリポジトリを開くだけ |

全機能はデフォルトで無効（Scoreboardを除く）。設定画面またはキーバインドから個別に有効化できます。

## プロジェクト構造

全バージョン共通のコードは `src/main/java/`、バージョンで中身が違うクラスは同じパッケージ構成のまま `src/mc/<範囲>/java/` にある（「マルチバージョン（Stonecutter）」参照）。下のツリーはパッケージの構成で、`McClient`・`Gfx`・多くの Mixin などは `src/mc/` 側にある。

```
src/main/java/com/astral/asttweaks/
├── ASTTweaks.java                    # メインエントリーポイント（ClientModInitializer）
├── compat/                           # Mod互換性
│   └── TweakerooCompat.java
├── config/                           # Cloth Configベース設定システム
│   ├── ModConfig.java                # Gson JSONベースのメイン設定（全フィールドを保持）
│   ├── ConfigScreen.java             # ModMenu統合エントリーポイント
│   ├── MainConfigScreen.java         # メイン設定画面（Cloth Config使用）
│   ├── PositionEditorScreen.java     # スコアボード位置エディタ画面
│   └── KeyComboEntry.java            # Cloth Config用キーコンボ入力エントリ
├── feature/                          # 15機能パッケージ
│   ├── Feature.java                  # 機能の基底インターフェース
│   ├── FeatureManager.java           # 機能の登録・管理（ClientTickEventsで呼び出し）
│   ├── scoreboard/                   # ScoreboardFeature, ScoreboardConfig, ScoreboardRenderer
│   ├── autoeat/                      # AutoEatFeature, AutoEatConfig, gui/{FoodListScreen, ButtonEntry, HungerBarEntry}
│   ├── automove/                     # AutoMoveFeature, AutoMoveConfig, MoveDirection
│   ├── autototem/                    # AutoTotemFeature, AutoTotemConfig
│   ├── autorepair/                   # AutoRepairFeature, AutoRepairConfig, gui/RepairItemListScreen
│   ├── entityculling/                # EntityCullingFeature, EntityCullingConfig, gui/{EntityListScreen, ItemEntityListScreen}
│   ├── lavahighlight/                # LavaHighlightFeature, LavaHighlightConfig, LavaFluidRenderHandler
│   ├── notepad/                      # NotepadFeature, NotepadConfig, NotepadScreen, NotepadStorage
│   ├── massgrindstone/               # MassGrindstoneFeature, MassGrindstoneConfig, gui/GrindstoneItemListScreen
│   ├── bonemealfilter/               # BoneMealFilterFeature, BoneMealFilterConfig, gui/BlockListScreen
│   ├── inventorysort/                # InventorySortFeature, InventorySortConfig, SortMode, SortTarget, SortRange, gui/ExcludedSlotScreen
│   ├── mousesensitivity/             # MouseSensitivityFeature, MouseSensitivityConfig
│   ├── silktouchswitch/              # SilkTouchSwitchFeature, SilkTouchSwitchConfig, gui/SilkTouchBlockListScreen
│   ├── autodrop/                     # AutoDropFeature, AutoDropConfig, gui/{AutoDropProtectedSlotScreen, AutoDropItemListScreen}
│   ├── villagerlink/                 # VillagerLinkFeature, VillagerLinkConfig
│   ├── villagerprotect/              # VillagerProtectFeature, VillagerProtectConfig
│   ├── villagertrade/                # VillagerTradeHighlightFeature, VillagerTradeHighlightConfig, TradeStatus
│   ├── pickprotect/                  # PickProtectFeature, PickProtectConfig, gui/PickProtectSlotScreen
│   ├── portalprotect/                # PortalProtectFeature, PortalProtectConfig
│   ├── blockentityculling/           # BlockEntityCullingFeature, BlockEntityCullingConfig, gui/BlockEntityListScreen
│   ├── starprompt/                   # StarPromptFeature, StarPromptScreen, GitHubStarClient（Device Flow とスター確認）
│   └── updatechecker/                # UpdateCheckerFeature, UpdateCheckerConfig, GitHubApiClient, GitHubRelease, UpdateNotification, CheckFrequency, UpdateAvailableScreen, UpdateDownloader, ResidualCleanup
├── mixin/                            # クライアントMixin（一部はバージョン限定）
│   ├── InGameHudMixin.java           # HUD描画（スコアボード等）
│   ├── AutoEatMixin.java             # 自動食事
│   ├── AutoEatStopUsingItemMixin.java # 食事中断判定
│   ├── AutoMoveInputMixin.java       # 自動移動の入力制御
│   ├── EntityRenderDispatcherMixin.java # エンティティ描画制御
│   ├── ClientPlayerTotemMixin.java   # トーテム自動補充
│   ├── HandledScreenMixin.java       # GUI操作（ソート・砥石等）
│   ├── SilkTouchToolSwitchMixin.java # シルクタッチツール切替
│   ├── PickBlockMixin.java           # Pick Block 保護スロット制御
│   └── sodium/                       # Sodium互換Mixin（任意、プラグイン制御）
│       ├── SodiumFluidRendererMixin.java
│       └── SodiumMixinPlugin.java
└── util/                             # ユーティリティ
    ├── KeyBindings.java              # キーバインド登録・エッジ検出処理
    ├── KeyCombo.java                 # 2キーコンボ表現（Gsonシリアライズ対応）
    ├── KeyInput.java                 # キー/マウス押下判定（バージョン差分吸収）
    ├── McClient.java                 # Minecraft クライアント API の差分吸収
    ├── Enchants.java / Foods.java / Ids.java  # エンチャント・食料・Identifier の差分吸収
    ├── ItemDisplay.java / VanillaItemData.java # タイトル画面でのアイテム表示（26.1+）
    └── gui/                          # Gfx, CompatScreen, CompatSelectionList, CompatListEntry, GuiEvents
```

## キーバインドシステム

MaLiLibではなく独自実装の`KeyCombo`を採用しています。**MC側のキー設定には登録されず**、Mod内の設定画面のみで管理されます。

- `util/KeyCombo.java`: `mainKey` + `modifierKey`の2キーコンボを表現（GLFWキーコード使用、Gsonで自動シリアライズ）
- `util/KeyBindings.java`: エッジ検出（押下フレーム判定）で各ホットキーアクションを発行
- `config/KeyComboEntry.java`: Cloth Configの設定画面でキーコンボを入力するためのカスタムエントリ

ホットキーの例: スコアボードトグル・ページ送り、Notepad起動、Inventory Sort実行、Mass Grindstone実行など。

## 新機能の追加ガイド

### 1. Featureクラスの作成

`feature/`配下に新しいパッケージを作成し、`Feature`インターフェースを実装:

```java
public class MyFeature implements Feature {
    @Override
    public String getId() { return "myfeature"; }

    @Override
    public String getName() { return "My Feature"; }

    @Override
    public void init() { /* 初期化処理 */ }

    @Override
    public void tick() { /* 毎tick処理（有効時のみ） */ }

    @Override
    public boolean isEnabled() { return ModConfig.getInstance().myFeatureEnabled; }

    @Override
    public void setEnabled(boolean enabled) {
        ModConfig.getInstance().myFeatureEnabled = enabled;
        ModConfig.getInstance().save();
    }
}
```

### 2. FeatureManagerへの登録

`FeatureManager.java`の`init()`メソッドに`registerFeature(new MyFeature())`を追加。

### 3. 設定の追加

1. **`ModConfig.java`**: 機能に必要な`public`フィールドを追加（Gsonシリアライズ対象）
2. **`MainConfigScreen.java`**: Cloth Configのビルダーにカテゴリ/エントリを追加
3. **キーバインド**: 必要なら`KeyBindings.java`にキーコンボ状態の前フレームフィールドとエッジ検出処理を追加、`ModConfig.java`に`KeyCombo`フィールドを追加
4. **言語ファイル**: `src/main/resources/assets/asttweaks/lang/en_us.json`と`ja_jp.json`に翻訳を追加

### 4. Mixinの追加（必要な場合）

1. `mixin/`配下にMixinクラスを作成
2. `asttweaks.mixins.json`の`client`配列に登録（Sodium依存なら`asttweaks.sodium.mixins.json`へ）。特定バージョンにしか無いクラスなら、`src/mc/<範囲>/java/` に置き、`build.gradle.kts` の `mixinProps` 側のリストに入れる
3. 注入先やシグネチャがバージョンで違う Mixin は、処理の本体を共通のクラスに置き、`src/mc/<範囲>/java/` には注入の宣言だけの薄い Mixin を範囲ごとに置く（例: `HandledScreenMixin` と `InventorySortButtons`）

## Mixin

**メイン Mixin** (`asttweaks.mixins.json`)、`defaultRequire: 1`:
- `InGameHudMixin` - HUD描画
- `AutoEatMixin` / `AutoEatStopUsingItemMixin` - 自動食事制御
- `AutoMoveInputMixin` - 自動移動入力
- `EntityRenderDispatcherMixin` - エンティティ描画制御
- `ClientPlayerTotemMixin` - トーテム自動補充
- `HandledScreenMixin` - GUI操作（ソート・砥石等）
- `SilkTouchToolSwitchMixin` - シルクタッチツール切替
- `PickBlockMixin` - Pick Block 保護スロット制御
- `ClientPlayNetworkHandlerMixin` - 村人への攻撃キャンセル、取引相手の記録
- `BlockEntityRenderDispatcherMixin` - ブロックエンティティ描画抑制と代替ブロック描画
- 1.21.11 以降のみ: `ClientInputAccessor`, `ClientDebugSubscriberMixin`, `ServerDebugSubscribersMixin`
- 1.21.11〜26.1.x のみ: `EntityHitboxDebugRendererMixin`（F3+B ヒットボックス描画が `shouldRender` を通らないため。26.2 以降はバニラが判定する）
- 1.21.4 以前のみ: `DebugInfoSenderMixin`（村人の脳のデバッグ情報を `DebugPackets` から送る。1.21.x はバニラの送信処理が空なので自分で `BrainDebugPayload` を組み立てる）, `VillageDebugRendererAccessor`
- 1.21.1 以前のみ: `VoidTradeInputMixin`, `MerchantScreenAccessor`, `MerchantScreenHandlerAccessor`
- 1.20.1 以前のみ: `VillageDebugRendererBrainAccessor`

**Sodium / Nvidium 互換 Mixin** (`asttweaks.sodium.mixins.json`, `asttweaks.nvidium.mixins.json`) - 1.19.4 のみ（他のバージョンでは空の設定になる）。

Mixin 設定 JSON のクラス一覧と `compatibilityLevel` は `build.gradle.kts` の `processResources` がバージョンごとに `${...}` を展開して作る（Stonecutter はリソースを処理しないため）。
バージョンによってクラスの有無が変わる Mixin を足すときは、`build.gradle.kts` の `mixinProps` も更新する。

難読化ありのバージョン（1.19.4 / 1.20.1）では Loom が jar の remap 時に Mixin のターゲット文字列も intermediary に変換するので、refmap は不要。

## Access Widener

使っていない（`KeyBinding.boundKey` 用の AW は撤去済み）。private メンバーが要るときは Accessor Mixin を使う。

## 依存関係

バージョンごとの依存バージョンは `stonecutter.properties.toml` の各 `["x.y.z"]` テーブルにある。

- **Fabric API**: 必須
- **Cloth Config**: 必須（`include` で同梱） - 設定画面GUI
- **ModMenu**: 推奨 - 設定画面エントリ
- **Litematica / MaLiLib**: 任意（`modCompileOnly`） - スキマティック関連の互換
- **Sodium / Nvidium**: 任意（`modCompileOnly`、1.19.4 のみ） - Lava Highlight の Sodium 互換 Mixin、Nvidium Chunk Fix

## コーディング規約

- インデント: 4スペース
- クラス名: PascalCase
- メソッド名/変数名: camelCase
- 定数: UPPER_SNAKE_CASE
- パッケージ: lowercase

## デバッグ

```bash
# デバッグログを有効にしてクライアント起動
./gradlew :1.19.4:runClient --debug-jvm
```

開発クライアントの設定ファイルは `run/<version>/config/asttweaks.json`、実環境では `.minecraft/config/asttweaks.json`（Gson pretty-print）。

## エージェント設定

### ビルドエージェント

ビルドはバックグラウンドエージェントで実行することで、メインコンテキストを消費しません：

```
Task tool使用時:
- subagent_type: "Bash"
- run_in_background: true
- prompt: "./gradlew build"
```

ビルド結果はTaskOutputまたはReadで確認できます。

## ブランチ運用

新しいブランチを切るときは **必ず `origin/main` の最新からブランチを作成する**。前のfeatureブランチ（例: `feat/v1.1.8-...`）を起点にしない。

- **理由**: 前のブランチが未マージのまま新ブランチの起点になると、そのブランチの変更がPRに含まれてしまい、レビュー範囲が肥大化したりマージコンフリクトが起きる可能性がある。
- **手順**:
  1. 作業前に `git fetch origin && git checkout -b feat/vX.Y.Z-foo origin/main` でmain最新から分岐
  2. 既に作業中の変更を別ブランチに移したい場合は `git stash` → `checkout -b ... origin/main` → `git stash pop`

## マルチバージョン（Stonecutter）

ブランチは `main` だけ。全バージョンを同じソースから [Stonecutter](https://stonecutter.kikugie.dev/) でビルドする。

### ファイル構成

- `settings.gradle.kts`: 対象バージョン一覧（`versions(...)`）と `vcsVersion`（コミット時に `src/` が展開されているバージョン、26.1.2）
- `stonecutter.gradle.kts`: `stonecutter active`（IDE で見るバージョン）、文字列置換ルール、`chiseledBuild` タスク
- `stonecutter.properties.toml`: `mod.*` と、バージョン別の依存バージョン（`deps.*`）、`mod.mc_compat`（`fabric.mod.json` の `minecraft` depends）
- `build.gradle.kts`: 全バージョン共通のビルドスクリプト。`sc.current.version` / `sc.current.parsed` でバージョン分岐する。`src/mc/<範囲>/java` のうち、そのバージョンが範囲に入るものをソースに加えるのもここ（`inRange`）
- `gradle.properties`: Gradle の設定と `loomx.loom_version` だけ

### ソースの分岐

`//?` コメントによる分岐は使わない（Stonecutter の機能としては残っているが、読みにくいのでやめた）。バージョンで中身が違うクラスは、同じパッケージ・同じクラス名のファイルを、対応するバージョンの範囲ごとに 1 つずつ素の Java で置く。

```
src/main/java/          全バージョン共通
src/mc/1.19/java/       1.19.x だけ
src/mc/1.19-1.20/java/  1.19.x〜1.20.x
src/mc/1.21.4/java/     1.21.4 だけ
src/mc/26.1/java/       26.1.x だけ
src/mc/26.2+/java/      26.2 以降すべて
```

- 範囲はディレクトリ名で表す（`X` / `X-Y` / `X+`）。境界は書いた桁数までで比べるので、`1.21` は 1.21.1 / 1.21.4 / 1.21.11 をすべて含み、`1.21.4` は 1.21.4 だけ、`26.1` は 26.1.2 を含む。新しい範囲が要るときはディレクトリを作るだけでよい
- あるクラスは、どのバージョンでもちょうど 1 つのディレクトリから入るように置く。足りない・重なっていると、そのバージョンのコンパイルが失敗する
- `src/mc/` 以下は書いた通りにコンパイルされる。下の文字列置換は効かないので、その範囲の Minecraft の名前をそのまま書く（1.21.4 以前なら `ResourceLocation`）。1.19 と 1.20 以降をまたぐ範囲（`1.19-1.20` など）で `level()` / `onGround()` が要るときは `EntityCompat` を使う
- 同じ内容を複数の範囲に重複させない。大きなクラスは `src/main/java` に残し、違う部分だけを小さなクラスにして `src/mc/` に出す（例: `VillagerLinkFeature` と `VillagerLinkBackend`、`AutoRestockConfig` と `AutoRestockItemData`、`ScoreboardRenderer` と `ScoreboardAccess`）
- 一部のバージョンにしか無い機能は、クラスをその範囲のディレクトリに置く。機能の登録と設定画面への追加は `feature/VersionFeatures`、`ModConfig` の設定項目は `config/VersionSpecificConfig`（どちらも範囲別）に書く
- 名前だけが違うシンボルは、`src/main/java` に限り `stonecutter.gradle.kts` の `replacements` で機械的に置換している: `Identifier`↔`ResourceLocation` と `npc.villager.Villager`↔`npc.Villager`（1.21.11 から）、`ContainerInput`↔`ClickType` と `handleContainerInput`↔`handleInventoryMouseClick`（26.1 から）、`BuiltInRegistries.X.getValue(`↔`.get(`（1.21.2 から）、`level()`↔`getLevel()` と `onGround()`↔`isOnGround()`（1.20 から）、`Math.clamp(`↔`Mth.clamp(`（26.4 から）。ソースは 26.1 側の名前で書く
- 差分が広い API は `util/` のヘルパー（実装は範囲別）に閉じ込めてあり、機能側のコードはバージョンを意識しない:
  - `McClient`（画面の取得/設定、HUD 非表示、F3 表示、チャット、チャンク再構築、アクションバー、選択スロット。26.2 で置き場所が変わったものは `ClientParts`、1.21.x と 1.21.11 以降で違う F3・選択スロットは `ClientState`、チャットとアクションバーの送り方は `Messages`）
  - `KeyInput`（キー/マウスの押下判定と表示名。26.3 は GLFW でなく SDL のキーコード）
  - `Enchants` / `Foods` / `Ids` / `Stacks`（エンチャント判定、食料情報、Identifier 生成、アイテムの分類と付加データ）、`Links`（URL を開く）
  - 1.21 以降の細かい差分: `Nbt`（NBT の読み出し。1.21.11 で Optional 系の API に変わった）、`VanillaLoad`（タイトル画面でのバニラデータ読み込み）、`ItemComponents`（コンテナの中身、コンポーネントの束縛判定）、`Enchantability`（1.21.2 で `Enchantable` コンポーネントに変わった）
  - `util/gui/`: `Gfx`（PoseStack / GuiGraphics / GuiGraphicsExtractor の描画 API を統一）、`CompatScreen`・`CompatSelectionList`・`CompatListEntry`・`CompatConfigEntry`（描画・入力メソッドのシグネチャ差を吸収する基底クラス）、`GuiEvents`（子ウィジェットへのイベント転送）
- `Gfx` の描画のうち 1.20〜1.21.4 で API が違う部分（テクスチャ・スプライト・背景）は `GuiDraw`、`KeyEvent` / `CharacterEvent` の生成は `KeyEvents`（26.4 で `KeyEvent` の引数が増えた）に分けてある
- 1.21.1 / 1.21.4 の `Screen.render` は自分で背景を描き、ぼかしは 1 フレームに 1 回しか描けないので、`CompatScreen` が先に背景を描いて `Screen.render` からの 2 回目を止めている
- 新しい画面は `Screen` でなく `CompatScreen`（リストは `CompatSelectionList` / `CompatListEntry`、Cloth Config の行は `CompatConfigEntry`）を継承し、`draw(Gfx, ...)` と `onMouseClicked(...)` 等のフックを実装する
- Stonecutter はリソースを処理しない。`fabric.mod.json` と `*.mixins.json` は `processResources` の `${...}` 展開でバージョン差を埋める
- バージョン限定の機能: Void Trade は 1.21.1 以前（1.21.2 で `MerchantMenu.stillValid` が村人との距離を見るようになり、取引画面が閉じられるため）、Nvidium Chunk Fix と Sodium 互換 Mixin は 1.19.4 のみ

### バージョンの追加・変更

1. `settings.gradle.kts` の `versions(...)` と `stonecutter.properties.toml` にバージョンを足す（依存は Modrinth / Fabric meta で確認）
2. `./gradlew :<version>:compileJava` でエラーを出し、壊れたクラスだけ新しい範囲のディレクトリに実装を足す（元のファイルは `26.1+` → `26.1-26.3` のように範囲を閉じて移す）。Minecraft の API は `~/.gradle/caches/fabric-loom/<version>/minecraft-client.jar`（26.x は難読化なし）を `javap` で確認できる
3. `./gradlew chiseledBuild` と `./gradlew :<version>:runClient -PmixinAudit` で確認する

### リリース

- タグは `v<mod.version>`（例: `v1.3.0`）1 つ。release.yml が全バージョンをビルドし、1 つのリリースに `ast-tweaks-1.3.0+mc<MC>.jar` を全部載せる
- アップデートチェッカーは jar 名の `mc1.21.4` などが自分の Minecraft バージョンと完全に一致する jar を選び、無ければ系列（`mc1.19` / `mc26.1` など）で 1 つだけ見つかった jar を使う。1.1.29 以前は `/releases/latest` の最初の jar を取るので、1.19.4 の jar を最初にアップロードしている
- 26.3 はキーコード体系が GLFW から SDL に変わっているため、既存設定のキーバインドは 26.3 では設定し直しが必要

## PR本文のスタイル

PR本文には **Summary のみ** を書く。以下は書かない:

- `## Test plan` セクション（チェックボックス一覧も含めて不要）
- `## 注意` / `## Notes` セクション（懸念点・副作用の追記も不要）
- 実機未検証である旨の注記や、使用時の注意喚起

ユーザーが必要と判断すれば自分で追記するので、Claudeから先回りして書かない。
