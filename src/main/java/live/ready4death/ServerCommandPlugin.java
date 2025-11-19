package live.ready4death;

import java.util.List;

import live.ready4death.anno.CommandAnno;
import live.ready4death.util.ClassScanner;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * <b>插件主入口</b>
 * 
 * @author VitaminAddicted
 * @since 8
 */
public class ServerCommandPlugin extends JavaPlugin {
    @Override
    public void onEnable() {
        this.getLogger().info("ServerCommandPlugin has been enabled!");

        // 动态加载所有被CommandAnno注解的命令类
        try {
            List<Class<?>> allClassList = ClassScanner.getClasses("live.ready4death");
            for (Class<?> clazz : allClassList) {
                if (!clazz.isAnnotationPresent(CommandAnno.class)) {
                    continue;
                }

                CommandAnno annotation = clazz.getAnnotation(CommandAnno.class);
                if (annotation.name().isBlank() || clazz.isAssignableFrom(CommandExecutor.class)) {
                    continue;
                }


                PluginCommand pluginCommand = this.getCommand(annotation.name());
                if (pluginCommand == null) {
                    this.getLogger().severe("Command " + annotation.name() + " not found!");
                    continue;
                }
                pluginCommand.setExecutor((CommandExecutor) clazz.getConstructor().newInstance());
                this.getLogger().info("Command " + annotation.name() + " is registered!");
            }
        } catch (Exception e) {
            this.getLogger().severe("Failed to load command configuration: " + e.getLocalizedMessage());
            this.onDisable();
        }
    }

    @Override
    public void onDisable() {
        this.getLogger().info("ServerCommandPlugin has been disabled.");
    }
}