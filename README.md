# 棋类对战平台（大作业第一阶段）

单人完成的面向对象的棋类对战平台。第一阶段实现五子棋与围棋的玩家-玩家对战、局面管理、终局判断、非法输入处理、悔棋、投子认负、存档与读档。同时提供**控制台命令行**与 **Swing 图形界面**两种形式，用户启动时可选择，两者共用同一套后端。

> 当前状态：代码与设计文档已完成；已在本地初始化 Git 仓库并保留完整的本地 Commit 记录，**未添加远程仓库、未上传网络**。

## 目录结构

```text
bigwork/
├── src/
│   ├── Main.java                    程序入口
│   └── bigwork/
│       ├── common/                  值对象与统一结果
│       ├── core/                    棋盘、棋子、棋子享元、通用棋局
│       ├── rule/                    五子棋/围棋规则策略
│       ├── factory/                 游戏简单工厂
│       ├── memento/                 局面快照与悔棋栈
│       ├── persist/                 存档仓库
│       ├── facade/                  外观层与会话
│       ├── session/                 状态模式
│       ├── client/                  控制台客户端与命令模式
│       ├── ui/                      组件化控制台界面
│       ├── gui/                     Swing 图形界面与控制器
│       └── selftest/                自测程序
├── docs/
│   ├── 设计文档-第一阶段.md
│   ├── UML.puml
│   └── 演示视频脚本.md
├── build.sh / run.sh / run-tests.sh / run-gui.sh / run-cli.sh
├── build.bat / run.bat / run-tests.bat / run-gui.bat / run-cli.bat
└── saves/                           建议的存档目录
```

## 编译与运行

环境要求：JDK 8 或更高版本。

在 Git Bash 中：

```bash
./build.sh
./run.sh          # 交互终端会弹出界面选择框
./run-gui.sh      # 直接启动 GUI
./run-cli.sh      # 直接启动命令行
./run-tests.sh
```

在 Windows 命令行中：

```bat
build.bat
run.bat
run-gui.bat
run-cli.bat
run-tests.bat
```

也可以手动编译：

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -Dfile.encoding=UTF-8 -cp out Main --gui    # 图形界面
java -Dfile.encoding=UTF-8 -cp out Main --cli    # 命令行
java -Dfile.encoding=UTF-8 -cp out bigwork.selftest.SelfTest
```

## 界面选择

| 启动方式 | 效果 |
|---|---|
| `run.sh` / `run.bat`（无参数） | 交互终端弹出选择框，可选命令行或 GUI |
| `--gui` / `run-gui.sh` / `run-gui.bat` | 直接进入图形界面 |
| `--cli` / `run-cli.sh` / `run-cli.bat` | 直接进入命令行 |

图形界面操作：选择棋种与棋盘大小后点「开始游戏」；鼠标点击棋盘交叉点落子（行列编号与控制台一致）；按钮支持虚着、悔棋、认负、保存、读取和提示显隐。棋子使用带立体效果的图片绘制，最后一手有标记。

对局进行中也可以直接切换棋种或棋盘大小：按钮会变为「开始新局」，状态区显示「待开新局：…」，点击后立即放弃当前对局并按新设置开局，**无需关闭窗口**。切换时反馈栏会给出即时提示。命令行仍遵循状态模式，`start` 在对局中不可直接用，需用 `restart`。

## 指令列表（命令行）

| 指令 | 说明 |
|---|---|
| `start <gomoku\|go> <8-19>` | 开始新游戏并设置棋盘大小 |
| `restart` | 重新开始当前棋局，沿用棋种和棋盘大小 |
| `play <行> <列>` | 在指定行列落子，先行后列，均从 1 开始 |
| `pass` | 虚着，仅围棋可用 |
| `undo` | 悔棋一步，每局最多 3 步 |
| `resign` | 当前行棋方投子认负 |
| `save <文件名>` | 保存当前局面 |
| `load <文件名>` | 读取存档覆盖当前局面 |
| `status` | 查看当前棋局摘要 |
| `help` | 查看所有指令 |
| `tips` | 隐藏或重新显示操作提示 |
| `exit` / `quit` | 退出程序 |

别名：`new` = `start`，`move` = `play`，`?` = `help`，`tip` = `tips`。

坐标约定：`play` 采用**先行后列**，均从 1 开始。例如 `play 5 1` 表示第 5 行第 1 列。棋盘上方数字是列号，左侧数字是行号。

## 规则约定

- 五子棋：黑先，横/竖/斜连成五子获胜，棋盘满平局，不允许虚着。
- 围棋：黑先，支持提子、禁自杀、简单劫、虚着；双方连续虚着终局。
- 围棋胜负：中国数子法（棋子数 + 围空），白棋贴 6.5 目。
- 悔棋：每局最多 3 步，超过或无可悔棋步时给出错误反馈。

## 设计文档

详见 [`docs/设计文档-第一阶段.md`](docs/设计文档-第一阶段.md)。
