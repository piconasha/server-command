package live.ready4death.command;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import live.ready4death.anno.CommandAnno;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * <b>生成一份关于服务器信息的报告。</b>
 * 
 * @author VitaminAddicted
 * @since 8
 */
@CommandAnno(name = "info")
public class InfoCommand implements CommandExecutor {
    public InfoCommand() {}

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        sender.sendMessage(Component.text("========== Server Info ==========", NamedTextColor.YELLOW));
        sender.sendMessage(this.generateOnlinePlayerCountText(sender));
        sender.sendMessage(this.generateServerTimeText());
        sender.sendMessage(Component.text("=================================", NamedTextColor.YELLOW));

        // 返回 true 表示命令执行成功
        return true;
    }

    // 获取当前在线玩家数量
    private TextComponent generateOnlinePlayerCountText(@NotNull CommandSender sender) {
        int onlinePlayerCount = sender.getServer().getOnlinePlayers().size();

        TextComponent onlinePlayerTextComponent = Component.text("Online Count: ", NamedTextColor.GREEN)
                .append(Component.text(onlinePlayerCount, NamedTextColor.WHITE));

        // 一些有趣（也许？）的吐槽
        return switch (onlinePlayerCount) {
            case 0 -> onlinePlayerTextComponent.append(Component.text("(What? It cannot be happening!)", NamedTextColor.RED));
            case 1 -> onlinePlayerTextComponent.append(Component.text("(Alone but not lonely, enjoy the warm silence~)", NamedTextColor.DARK_AQUA));
            case 2 -> onlinePlayerTextComponent.append(Component.text("(Say hello to another one?)", NamedTextColor.YELLOW));
            default -> onlinePlayerTextComponent;
        };
    }

    private TextComponent generateServerTimeText() {
        String utcTimestampString = Instant.now().atZone(ZoneOffset.UTC)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return Component.text("Server UTC Time: ", NamedTextColor.GREEN)
                .append(Component.text(utcTimestampString, NamedTextColor.WHITE));
    }
}
