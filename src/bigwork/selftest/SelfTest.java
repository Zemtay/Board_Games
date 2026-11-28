package bigwork.selftest;

import bigwork.client.CommandParser;
import bigwork.common.GamePhase;
import bigwork.common.GameViewData;
import bigwork.common.Move;
import bigwork.common.Position;
import bigwork.common.Result;
import bigwork.common.StoneColor;
import bigwork.core.Game;
import bigwork.facade.GameFacade;
import bigwork.factory.GameFactory;
import bigwork.gui.BoardGeometry;
import bigwork.gui.GuiController;
import bigwork.gui.GuiView;
import bigwork.gui.StoneImageFactory;
import bigwork.persist.MementoRepository;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * 不依赖第三方测试框架的自测程序，覆盖第一阶段主要规则与异常场景。
 */
public final class SelfTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testGomokuWin();
        testGomokuInvalidMoves();
        testGoCapture();
        testGoSuicideIsIllegal();
        testGoPassEndsGame();
        testUndoLimit();
        testSaveAndLoad();
        testFacadeSaveLoadContinue();
        testFactoryValidation();
        testCommandParser();
        testFacadeRowColumnMapping();
        testStateRestrictionsAndRestart();
        testGuiComponents();

        System.out.println();
        System.out.println("自测结束：通过 " + passed + " 项，失败 " + failed + " 项。");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testGomokuWin() {
        Game game = new GameFactory().create("gomoku", 8);
        for (int i = 0; i < 4; i++) {
            game.play(Move.place(Position.of(i, 0)));
            game.play(Move.place(Position.of(i, 1)));
        }
        Result result = game.play(Move.place(Position.of(4, 0)));
        check("五子棋横向连五获胜", result.isOk()
                && game.getPhase() == GamePhase.FINISHED
                && game.getWinner() == StoneColor.BLACK);
    }

    private static void testGomokuInvalidMoves() {
        Game game = new GameFactory().create("gomoku", 8);
        game.play(Move.place(Position.of(0, 0)));
        game.play(Move.place(Position.of(0, 1)));

        Result occupied = game.play(Move.place(Position.of(0, 0)));
        check("五子棋拒绝重复落子", !occupied.isOk() && occupied.getMessage().contains("已有棋子"));

        Result outside = game.play(Move.place(Position.of(19, 0)));
        check("五子棋拒绝越界落子", !outside.isOk() && outside.getMessage().contains("超出"));

        Result pass = game.play(Move.pass());
        check("五子棋拒绝虚着", !pass.isOk() && pass.getMessage().contains("不允许虚着"));
    }

    private static void testGoCapture() {
        Game game = new GameFactory().create("go", 8);
        game.play(Move.place(Position.of(1, 0)));
        game.play(Move.place(Position.of(0, 0)));
        Result capture = game.play(Move.place(Position.of(0, 1)));

        check("围棋提子成功", capture.isOk()
                && capture.getMessage().contains("提")
                && game.getBoard().getColor(Position.of(0, 0)) == StoneColor.EMPTY);
    }

    private static void testGoSuicideIsIllegal() {
        Game game = new GameFactory().create("go", 8);
        game.play(Move.place(Position.of(1, 0)));
        game.play(Move.place(Position.of(0, 1)));
        game.play(Move.place(Position.of(1, 1)));
        game.play(Move.place(Position.of(5, 5)));
        game.play(Move.place(Position.of(0, 2)));

        Result suicide = game.play(Move.place(Position.of(0, 0)));
        check("围棋拒绝自杀手", !suicide.isOk() && suicide.getMessage().contains("自杀"));
    }

    private static void testGoPassEndsGame() {
        Game game = new GameFactory().create("go", 8);
        game.play(Move.pass());
        Result end = game.play(Move.pass());

        check("双方连续虚着后围棋终局", end.isOk()
                && game.getPhase() == GamePhase.FINISHED
                && game.getWinner() == StoneColor.WHITE
                && end.getMessage().contains("中国数子"));
    }

    private static void testUndoLimit() {
        Game game = new GameFactory().create("gomoku", 8);
        game.play(Move.place(Position.of(0, 0)));
        game.play(Move.place(Position.of(1, 0)));
        game.play(Move.place(Position.of(2, 0)));
        game.play(Move.place(Position.of(3, 0)));

        check("前三次悔棋成功", game.undo().isOk() && game.undo().isOk() && game.undo().isOk());
        Result fourth = game.undo();
        check("第四次悔棋被拒绝", !fourth.isOk() && fourth.getMessage().contains("上限"));

        Game empty = new GameFactory().create("gomoku", 8);
        Result noMove = empty.undo();
        check("无棋可悔时给出错误", !noMove.isOk() && noMove.getMessage().contains("没有可悔"));
    }

    private static void testSaveAndLoad() {
        GameFactory factory = new GameFactory();
        MementoRepository repository = new MementoRepository(factory);
        Game game = factory.create("go", 9);
        game.play(Move.place(Position.of(2, 2)));
        game.play(Move.place(Position.of(3, 3)));
        game.play(Move.pass());

        try {
            File file = File.createTempFile("bigwork-selftest", ".save");
            String path = file.getAbsolutePath();
            repository.save(game, path);
            Game loaded = repository.load(path);

            check("存档读档后棋盘一致", loaded.getBoard().equals(game.getBoard()));
            check("存档读档后行棋方一致", loaded.getCurrentPlayer() == game.getCurrentPlayer());
            check("存档读档后连续虚着数一致",
                    loaded.getConsecutivePasses() == game.getConsecutivePasses());
            if (!file.delete()) {
                file.deleteOnExit();
            }
        } catch (Exception e) {
            check("存档读档异常：" + e.getMessage(), false);
        }
    }

    private static void testFacadeSaveLoadContinue() {
        try {
            File file = File.createTempFile("bigwork-facade", ".save");
            String path = file.getAbsolutePath();

            GameFacade playing = new GameFacade();
            playing.start("gomoku", 8);
            playing.place(1, 1);
            check("对局中保存成功", playing.save(path).isOk());
            check("保存后可继续落子", playing.place(1, 2).isOk());

            GameFacade loaded = new GameFacade();
            check("读档成功", loaded.load(path).isOk());
            check("读档后阶段为进行中",
                    loaded.getViewData().getPhase() == GamePhase.PLAYING);
            check("读档后可继续落子", loaded.place(2, 2).isOk());

            GameFacade finished = new GameFacade();
            finished.start("go", 9);
            finished.pass();
            finished.pass();
            check("终局阶段存档成功", finished.save(path).isOk());
            check("终局存档读档成功", loaded.load(path).isOk());
            check("终局存档读档后阶段仍为终局",
                    loaded.getViewData().getPhase() == GamePhase.FINISHED);
            check("终局存档读档后落子被拒绝", !loaded.place(3, 3).isOk());

            if (!file.delete()) {
                file.deleteOnExit();
            }
        } catch (Exception e) {
            check("外观层读档续弈异常：" + e.getMessage(), false);
        }
    }

    private static void testFactoryValidation() {
        GameFactory factory = new GameFactory();
        boolean sizeRejected = false;
        boolean typeRejected = false;
        try {
            factory.create("gomoku", 7);
        } catch (IllegalArgumentException e) {
            sizeRejected = true;
        }
        try {
            factory.create("chess", 8);
        } catch (IllegalArgumentException e) {
            typeRejected = true;
        }
        check("工厂拒绝非法棋盘大小", sizeRejected);
        check("工厂拒绝未知棋类", typeRejected);
        check("工厂接受边界大小 19", factory.isValidSize(19) && !factory.isValidSize(20));
    }

    private static void testCommandParser() {
        CommandParser parser = new CommandParser();
        CommandParser.ParsedCommand parsed = parser.parse("  PLAY   3  4  ");
        check("命令解析忽略大小写和多余空格",
                "play".equals(parsed.getName())
                        && parsed.getArgs().length == 2
                        && "3 4".equals(CommandParser.join(parsed.getArgs())));
    }

    private static void testFacadeRowColumnMapping() {
        GameFacade facade = new GameFacade();
        facade.start("gomoku", 8);
        facade.place(3, 5);
        check("外观层按先行后列映射坐标",
                facade.getViewData().getBoardColor(4, 2) == StoneColor.BLACK
                        && facade.getViewData().getBoardColor(2, 4) == StoneColor.EMPTY
                        && Position.of(4, 2).toString().equals("(3,5)"));
    }

    private static void testStateRestrictionsAndRestart() {
        GameFacade facade = new GameFacade();
        Result beforeStart = facade.place(1, 1);
        check("未开始时拒绝落子", !beforeStart.isOk() && beforeStart.getMessage().contains("尚未开始"));

        Result started = facade.start("gomoku", 8);
        check("外观层成功开始游戏", started.isOk());
        Result passInGomoku = facade.pass();
        check("五子棋中拒绝虚着", !passInGomoku.isOk());

        facade.place(1, 1);
        check("落子后棋谱有一条记录", facade.getViewData().getMoveLog().size() == 1);
        Result restarted = facade.restart();
        check("重新开始清空棋谱", restarted.isOk() && facade.getViewData().getMoveLog().isEmpty());

        Result startWhilePlaying = facade.start("go", 9);
        check("命令行 start 仍受阶段约束", !startWhilePlaying.isOk());
    }

    private static void testGuiComponents() {
        BoardGeometry geometry = new BoardGeometry(19, 600, 600);
        int first = geometry.lineAt(0);
        int last = geometry.lineAt(18);
        check("GUI 首末网格线位于面板内", first > 0 && last < 600);
        check("GUI 像素换算到左上角交叉点",
                geometry.rowAt(first) == 0 && geometry.colAt(first) == 0);
        check("GUI 像素换算到右下角交叉点",
                geometry.rowAt(last) == 18 && geometry.colAt(last) == 18);
        check("GUI 忽略棋盘外的点击",
                geometry.colAt(first - geometry.getSpacing()) == -1
                        && geometry.rowAt(last + geometry.getSpacing()) == -1);

        BoardGeometry small = new BoardGeometry(8, 400, 400);
        check("GUI 8 路棋盘坐标换算正确",
                small.rowAt(small.lineAt(7)) == 7 && small.colAt(small.lineAt(7)) == 7);

        BufferedImage black = StoneImageFactory.getInstance().getStone(StoneColor.BLACK, 24);
        BufferedImage cached = StoneImageFactory.getInstance().getStone(StoneColor.BLACK, 24);
        check("GUI 棋子图片被享元复用", black != null && black == cached);
        check("GUI 空格不生成棋子图片",
                StoneImageFactory.getInstance().getStone(StoneColor.EMPTY, 24) == null);

        GuiController controller = new GuiController();
        controller.bind(new GuiView() {
            public void render(GameViewData data) {
            }

            public void showFeedback(Result result) {
            }

            public void setTipsVisible(boolean visible) {
            }
        });
        controller.startGame("gomoku", 8);
        controller.onBoardClick(5, 1);
        check("GUI 控制器把点击转发到后端",
                controller.getFacade().getViewData().getBoardColor(0, 4) == StoneColor.BLACK);

        controller.startGame("go", 19);
        check("GUI 对局中可切换棋种开新局",
                "围棋".equals(controller.getFacade().getViewData().getGameName())
                        && controller.getFacade().getViewData().getSize() == 19
                        && controller.getFacade().getViewData().getMoveLog().isEmpty()
                        && controller.getFacade().getViewData().getBoardColor(0, 4) == StoneColor.EMPTY);

        controller.toggleTips();
        check("GUI 控制器可切换提示显隐", !controller.isTipsVisible());
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }
}
