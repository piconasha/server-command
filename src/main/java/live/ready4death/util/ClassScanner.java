package live.ready4death.util;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * 类扫描工具类
 */
public class ClassScanner {

    /**
     * 获取指定包下的所有类
     *
     * @param packageName 包名（例如：com.example.minecraft）
     * @return 包下所有类的Class对象列表
     * @throws IOException 如果读取文件或JAR时发生错误
     * @throws ClassNotFoundException 如果类加载失败
     */
    public static List<Class<?>> getClasses(String packageName) throws IOException, ClassNotFoundException {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        String path = packageName.replace('.', '/');
        Enumeration<URL> resources = classLoader.getResources(path);

        List<Class<?>> classes = new ArrayList<>();
        List<File> dirs = new ArrayList<>();

        // 收集所有目录
        while (resources.hasMoreElements()) {
            URL resource = resources.nextElement();
            dirs.add(new File(resource.getFile()));
        }

        // 从目录中查找类
        for (File directory : dirs) {
            classes.addAll(findClasses(directory, packageName));
        }

        // 从JAR文件中查找类
        String jarPath = ClassScanner.class.getProtectionDomain().getCodeSource().getLocation().getPath();
        if (jarPath.endsWith(".jar")) {
            classes.addAll(findClassesInJar(jarPath, packageName));
        }

        return classes;
    }

    /**
     * 在目录中递归查找类文件
     *
     * @param directory 要搜索的目录
     * @param packageName 包名
     * @return 找到的类列表
     * @throws ClassNotFoundException 如果类加载失败
     */
    private static List<Class<?>> findClasses(File directory, String packageName) throws ClassNotFoundException {
        List<Class<?>> classes = new ArrayList<>();

        if (!directory.exists()) {
            return classes;
        }

        File[] files = directory.listFiles();
        if (files == null) {
            return classes;
        }

        for (File file : files) {
            if (file.isDirectory()) {
                // 递归搜索子目录
                classes.addAll(findClasses(file, packageName + "." + file.getName()));
            } else if (file.getName().endsWith(".class")) {
                // 加载类文件
                String className = packageName + '.' + file.getName().substring(0, file.getName().length() - 6);
                try {
                    Class<?> clazz = Class.forName(className);
                    classes.add(clazz);
                } catch (NoClassDefFoundError | ExceptionInInitializerError ignored) {}
            }
        }

        return classes;
    }

    /**
     * 在JAR文件中查找类
     *
     * @param jarPath JAR文件路径
     * @param packageName 包名
     * @return 找到的类列表
     * @throws IOException 如果读取JAR文件失败
     * @throws ClassNotFoundException 如果类加载失败
     */
    private static List<Class<?>> findClassesInJar(String jarPath, String packageName)
            throws IOException, ClassNotFoundException {
        List<Class<?>> classes = new ArrayList<>();
        String packagePath = packageName.replace('.', '/');

        try (JarFile jarFile = new JarFile(jarPath)) {
            Enumeration<JarEntry> entries = jarFile.entries();

            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String entryName = entry.getName();

                if (entryName.startsWith(packagePath) && entryName.endsWith(".class")) {
                    // 转换路径为类名
                    String className = entryName
                            .replace('/', '.')
                            .replace(".class", "");

                    try {
                        Class<?> clazz = Class.forName(className);
                        classes.add(clazz);
                    } catch (NoClassDefFoundError | ExceptionInInitializerError ignored) {}
                }
            }
        }

        return classes;
    }
}