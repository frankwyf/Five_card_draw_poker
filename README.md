# Five-Card Draw Poker (Java)

Java implementation of core five-card draw poker modeling and hand statistics.

This repository is prepared for open-source portfolio use: personal/school-identifying artifacts were removed, project docs were rewritten, and build/test workflow is documented below.

## English

### Features

- Standard 52-card deck model
- Poker hand model with hand-type detection (pair, two pairs, three/four of a kind, full house, flush, straight)
- Probability simulation app (`PokerStats`) that runs multiple trials and writes logs
- Unit tests with JUnit 5

### Project Structure

- `src/main/java/comp1721/cwk2`: core source code
- `src/test/java/comp1721/cwk2`: test cases
- `build.gradle`: Gradle build and run tasks

### Requirements

- JDK 11+ (recommended: JDK 17)
- No manual Gradle install needed (wrapper included)

### Build and Test

Windows:

```powershell
.\gradlew.bat clean test
```

macOS/Linux:

```bash
./gradlew clean test
```

### Run Simulation

Windows:

```powershell
.\gradlew.bat run
```

macOS/Linux:

```bash
./gradlew run
```

Default run writes simulation logs to `build/log.txt`.

## 中文

### 项目简介

这是一个基于 Java 的五张抽牌扑克练习项目，包含牌组与手牌建模、牌型判断以及概率模拟程序。

### 主要功能

- 52 张标准扑克牌模型
- 手牌牌型识别：一对、两对、三条、四条、葫芦、同花、顺子
- 使用 `PokerStats` 进行多轮模拟并输出日志
- 基于 JUnit 5 的单元测试

### 运行方式

Windows:

```powershell
.\gradlew.bat clean test
.\gradlew.bat run
```

macOS/Linux:

```bash
./gradlew clean test
./gradlew run
```

### 说明

- 首次执行 Gradle Wrapper 可能会下载依赖，耗时较长。
- 日志默认生成在 `build/log.txt`。

## 日本語

### 概要

このプロジェクトは、Java で実装した 5 カードドローポーカーの基礎モデルです。デッキ管理、役判定、統計シミュレーションを含みます。

### 主な機能

- 52 枚デッキの管理
- 役判定（ワンペア、ツーペア、スリーカード、フォーカード、フルハウス、フラッシュ、ストレート）
- `PokerStats` による反復シミュレーションとログ出力
- JUnit 5 によるテスト

### 実行方法

Windows:

```powershell
.\gradlew.bat clean test
.\gradlew.bat run
```

macOS/Linux:

```bash
./gradlew clean test
./gradlew run
```

### 備考

- 初回の Gradle 実行時は依存関係の取得で時間がかかる場合があります。
- ログは `build/log.txt` に出力されます。

## License

See `LICENSE`.

