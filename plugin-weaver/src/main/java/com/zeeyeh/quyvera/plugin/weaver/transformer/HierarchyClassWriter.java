package com.zeeyeh.quyvera.plugin.weaver.transformer;

import com.zeeyeh.quyvera.plugin.weaver.exception.WeaverErrorCode;
import com.zeeyeh.quyvera.plugin.weaver.exception.WeaverException;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * 从class资源读取层级关系，不在Transformer里调用Class.forName.
 * @author Qinloren
 * @date 2026/12/30 13:19
 */
final class HierarchyClassWriter extends ClassWriter {
    private record Info(String parent, List<String> interfaces, boolean anInterface) {
    }

    private final ClassLoader loader;
    private final Map<String, Info> cache = new HashMap<>();

    HierarchyClassWriter(ClassReader reader, int flags, ClassLoader loader) {
        super(reader, flags);
        this.loader = loader;
        cache.put(reader.getClassName(), read(reader));
    }

    private static Info read(ClassReader r) {
        return new Info(r.getSuperName(), List.of(r.getInterfaces()),
            (r.getAccess() & Opcodes.ACC_INTERFACE) != 0);
    }


    private Info info(String name) {
        Info known = cache.get(name);
        if (known != null) {
            return known;
        }
        try (InputStream in = loader.getResourceAsStream(name + ".class")) {
            if (in == null) {
                throw new WeaverException(WeaverErrorCode.HIERARCHY_CLASS_NOT_FOUND, "无法解析继承层级中的类: " + name);
            }
            ClassReader reader;
            try {
                reader = new ClassReader(in);
            } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
                throw new WeaverException(WeaverErrorCode.TARGET_CLASS_FORMAT_INVALID, "继承层级中的类字节码不合法: " + name, e);
            }
            if (!reader.getClassName().equals(name)) {
                throw new WeaverException(WeaverErrorCode.HIERARCHY_CLASS_NAME_MISMATCH, "类资源名称不匹配: " + name);
            }
            Info i = read(reader);
            cache.put(name, i);
            return i;
        } catch (IOException e) {
            throw new WeaverException(WeaverErrorCode.HIERARCHY_CLASS_READ_FAILED, "读取类层级失败: " + name, e);
        }
    }


    private static boolean array(String name) {
        return name.startsWith("[");
    }

    private static boolean primitive(String descriptor) {
        return descriptor.length() == 1 && "ZCBSIFJD".contains(descriptor);
    }

    private static String reference(String descriptor) {
        return descriptor.startsWith("L") ? descriptor.substring(1, descriptor.length() - 1) : descriptor;
    }

    private static String descriptor(String reference) {
        return array(reference) ? reference : "L" + reference + ";";
    }

    private boolean assignable(String target, String source) {
        if (target.equals(source) || target.equals("java/lang/Object")) {
            return true;
        }
        if (array(source)) {
            if (target.equals("java/lang/Cloneable") || target.equals("java/io/Serializable")) {
                return true;
            }
            if (!array(target)) {
                return false;
            }
            String a = target.substring(1), b = source.substring(1);
            if (primitive(a) || primitive(b)) {
                return a.equals(b);
            }
            return assignable(reference(a), reference(b));
        }
        if (array(target)) {
            return false;
        }
        Deque<String> pending = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        pending.add(source);
        while (!pending.isEmpty()) {
            String current = pending.removeFirst();
            if (!visited.add(current)) {
                continue;
            }
            if (target.equals(current)) {
                return true;
            }
            Info i = info(current);
            if (i.parent() != null) {
                pending.add(i.parent());
            }
            pending.addAll(i.interfaces());
        }
        return false;
    }

    @Override
    protected String getCommonSuperClass(String a, String b) {
        if (assignable(a, b)) {
            return a;
        }
        if (assignable(b, a)) {
            return b;
        }
        if (array(a) && array(b)) {
            String ac = a.substring(1), bc = b.substring(1);
            if (!primitive(ac) && !primitive(bc)) {
                return "[" + descriptor(getCommonSuperClass(reference(ac), reference(bc)));
            }
            return "java/lang/Object";
        }
        if (array(a) || array(b) || info(a).anInterface() || info(b).anInterface()) {
            return "java/lang/Object";
        }
        String parent = info(a).parent();
        while (parent != null) {
            if (assignable(parent, b)) {
                return parent;
            }
            parent = info(parent).parent();
        }
        return "java/lang/Object";
    }
}
