package live.ready4death.command;

import live.ready4death.anno.CommandAnno;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;

/**
 * 速度提升命令处理器
 * 提供速度效果的添加和清除功能
 */
@CommandAnno(name = "speed-up")
public class SpeedUpCommand implements CommandExecutor {

    // 常量定义
    private static final String COMMAND_ONLY_FOR_PLAYER = "§c only players can execute this command!";
    private static final String SPEED_EFFECT_REMOVED_MESSAGE = "Speed effect removed.";
    private static final String SPEED_EFFECT_APPLY_MESSAGE = "Speed up for %d seconds.";
    private static final String USAGE_HEADER = "Usage: speed-up";
    private static final String USAGE_CLEAN = "/speed-up clean";
    private static final String USAGE_APPLY = "/speed-up <speedLv> <time>(second)";
    private static final String CLEAN_COMMAND = "clean";
    private static final int TICKS_PER_SECOND = 20;

    /**
     * 命令执行入口
     *
     * @param sender 命令发送者
     * @param command 命令对象
     * @param label 命令标签
     * @param args 命令参数
     * @return 命令执行结果
     */
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        // 验证命令发送者必须是玩家
        if (!validateSender(sender)) {
            return true;
        }

        Player player = (Player) sender;

        // 根据参数数量处理不同的命令
        switch (args.length) {
            case 1 -> handleSingleArgumentCommand(player, args[0]);
            case 2 -> handleDoubleArgumentCommand(player, args[0], args[1]);
            default -> printUsage(player);
        }

        return true;
    }

    /**
     * 验证命令发送者是否为玩家
     *
     * @param sender 命令发送者
     * @return true
     */
    private boolean validateSender(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Component.text(COMMAND_ONLY_FOR_PLAYER, NamedTextColor.RED));
            return false;
        }
        return true;
    }

    /**
     * 处理单参数命令（clean 或无效参数）
     *
     * @param player 玩家对象
     * @param arg 第一个参数
     */
    private void handleSingleArgumentCommand(Player player, String arg) {
        if (CLEAN_COMMAND.equalsIgnoreCase(arg)) {
            removeSpeedEffect(player);
        } else {
            printUsage(player);
        }
    }

    /**
     * 处理双参数命令（速度等级和持续时间）
     *
     * @param player 玩家对象
     * @param speedLevelStr 速度等级字符串
     * @param durationStr 持续时间字符串
     */
    private void handleDoubleArgumentCommand(Player player, String speedLevelStr, String durationStr) {
        try {
            int speedLevel = Integer.parseInt(speedLevelStr) - 1;
            int duration = Integer.parseInt(durationStr);

            // 验证参数有效性
            if (speedLevel < 0 || duration <= 0) {
                printUsage(player);
                return;
            }

            applySpeedEffect(player, speedLevel, duration);
        } catch (NumberFormatException e) {
            // 参数格式错误时显示使用方法
            printUsage(player);
        }
    }

    /**
     * 移除玩家的速度效果
     *
     * @param player 玩家对象
     */
    private void removeSpeedEffect(Player player) {
        if (player.hasPotionEffect(PotionEffectType.SPEED)) {
            player.removePotionEffect(PotionEffectType.SPEED);
            player.sendMessage(Component.text(SPEED_EFFECT_REMOVED_MESSAGE, NamedTextColor.GREEN));
        } else {
            player.sendMessage(Component.text("You don't have speed effect.", NamedTextColor.GRAY));
        }
    }

    /**
     * 为玩家应用速度效果
     *
     * @param player 玩家对象
     * @param speedLevel 速度等级（0-based）
     * @param duration 持续时间（秒）
     */
    private void applySpeedEffect(Player player, int speedLevel, int duration) {
        // 先移除已有的速度效果
        if (player.hasPotionEffect(PotionEffectType.SPEED)) {
            player.removePotionEffect(PotionEffectType.SPEED);
        }

        // 创建并应用新的速度效果
        PotionEffect speedEffect = new PotionEffect(PotionEffectType.SPEED, duration * TICKS_PER_SECOND, speedLevel);

        player.addPotionEffect(speedEffect);
        player.sendMessage(Component.text(String.format(SPEED_EFFECT_APPLY_MESSAGE, duration), NamedTextColor.GREEN));
    }

    /**
     * 显示命令使用方法
     *
     * @param player 玩家对象
     */
    private void printUsage(Player player) {
        player.sendMessage(Component.text(USAGE_HEADER, NamedTextColor.RED));
        player.sendMessage(Component.text(USAGE_CLEAN, NamedTextColor.YELLOW));
        player.sendMessage(Component.text(USAGE_APPLY, NamedTextColor.YELLOW));
    }
}