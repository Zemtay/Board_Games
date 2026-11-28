# 棋类对战平台（大作业第一阶段）

单人完成的面向对象的棋类对战平台。第一阶段实现五子棋与围棋的玩家-玩家对战、局面管理、终局判断、非法输入处理、悔棋、投子认负、存档与读档。界面为控制台命令行。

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
│       └── selftest/                自测程序
├── docs/
│   ├── 设计文档-第一阶段.md
│   ├── UML.puml
│   └── 演示视频脚本.md
├── build.sh / run.sh / run-tests.sh
├── build.bat / run.bat / run-tests.bat
└── saves/                           建议的存档目录
```

## 编译与运行

环境要求：JDK 8 或更高版本。

在 Git Bash 中：

```bash
./build.sh
./run.sh
./run-tests.sh
```

在 Windows 命令行中：

```bat
build.bat
run.bat
run-tests.bat
```

也可以手动编译：

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -Dfile.encoding=UTF-8 -cp out Main
java -Dfile.encoding=UTF-8 -cp out bigwork.selftest.SelfTest
```

## 指令列表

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
