import java.nio.file.*;
import java.util.jar.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

class PatchAlbum implements Opcodes {
    public static void main(String[] args) throws Exception {
        try (var source = new JarFile(args[0]);
             var output = new JarOutputStream(Files.newOutputStream(Path.of(args[1]), StandardOpenOption.CREATE_NEW))) {
            int patched = 0;
            for (var entry : source.stream().toList()) {
                byte[] data = source.getInputStream(entry).readAllBytes();
                if (entry.getName().endsWith("/album/AlbumScreen.class")) {
                    data = patch(data);
                    patched++;
                }
                if (entry.getName().endsWith("/textbox/TextBox.class")) data = fixClick(data);
                output.putNextEntry(new JarEntry(entry.getName()));
                output.write(data);
                output.closeEntry();
            }
            if (patched != 1) throw new IllegalStateException("Expected one AlbumScreen");
        }
    }

    static byte[] fixClick(byte[] data) {
        var type = new ClassNode();
        new ClassReader(data).accept(type, 0);
        int count = 0;
        for (var method : type.methods) {
            if (!method.name.equals("mouseClicked")) continue;
            for (var op : method.instructions.toArray()) {
                if (!(op instanceof FieldInsnNode field) || !field.name.equals("isHovered")) continue;
                var coordinates = new InsnList();
                coordinates.add(new VarInsnNode(DLOAD, 3));
                coordinates.add(new VarInsnNode(DLOAD, 5));
                coordinates.add(new MethodInsnNode(INVOKEVIRTUAL, type.name, "isMouseOver", "(DD)Z", false));
                method.instructions.insertBefore(op, coordinates);
                method.instructions.remove(op);
                count++;
            }
        }
        if (count != 1) throw new IllegalStateException("Unexpected TextBox click layout");
        var writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        type.accept(writer);
        return writer.toByteArray();
    }
    static byte[] patch(byte[] data) {
        var type = new ClassNode();
        new ClassReader(data).accept(type, 0);
        int wipes = 0, branches = 0, tooltips = 0;
        for (var method : type.methods) {
            if (method.name.equals("lambda$mouseClicked$0")
                    && java.util.Arrays.stream(method.instructions.toArray()).anyMatch(
                    op -> op instanceof MethodInsnNode call && call.name.equals("setText")
                    && call.owner.endsWith("/textbox/TextBox"))) {
                method.instructions.clear();
                method.localVariables = null;
                method.instructions.add(new InsnNode(RETURN));
                wipes++;
            }
            for (var op : method.instructions.toArray()) {
                if (method.name.equals("mouseClicked") && op.getOpcode() == ICONST_3
                        && op.getNext().getOpcode() == IF_ICMPNE) {
                    // Remove the clear shortcut's match against SDL right click.
                    method.instructions.set(op, new InsnNode(ICONST_M1));
                    branches++;
                }
                if (op instanceof LdcInsnNode key && "gui.exposure.album.right_click_to_clear".equals(key.cst)) {
                    var translate = op.getNext();
                    var add = translate.getNext();
                    if (!(add instanceof MethodInsnNode call) || !call.owner.equals("java/util/List")
                            || !call.name.equals("add") || add.getNext().getOpcode() != POP) {
                        throw new IllegalStateException("Unexpected tooltip instructions");
                    }
                    method.instructions.remove(add.getNext());
                    method.instructions.remove(add);
                    method.instructions.remove(translate);
                    method.instructions.remove(op.getPrevious()); // List receiver
                    method.instructions.remove(op);
                    tooltips++;
                }
            }
        }
        if (wipes != 1 || branches != 1 || tooltips != 1)
            throw new IllegalStateException("Unexpected R7 layout: " + wipes + "/" + branches + "/" + tooltips);
        var writer = new ClassWriter(0);
        type.accept(writer);
        return writer.toByteArray();
    }
}
