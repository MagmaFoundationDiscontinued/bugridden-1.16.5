package org.magmafoundation.magma.patcher.impl;

import org.magmafoundation.magma.patcher.Patcher;
import org.magmafoundation.magma.remapper.v2.ReflectionMapping;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * DynmapPatcher
 *
 * @author Hexeption admin@hexeption.co.uk
 * @since 15/07/2021 - 05:07 pm
 */
@Patcher.PatcherInfo(name = "Dynmap", description = "Fix Dynamp not finding the correct nms class")
public class DynmapPatcher extends Patcher {


	@Override
	public byte[] transform(String className, byte[] clazz) {
		if (className.equals("org.dynmap.bukkit.helper.BukkitVersionHelperCB")) {
			return patchBukkitVersion(clazz);
		}
		return clazz;
	}

	private byte[] patchBukkitVersion(byte[] clazz) {
		ClassReader reader = new ClassReader(clazz);
		ClassNode node = new ClassNode();
		reader.accept(node, 0);

		for (MethodNode methodNode : node.methods) {
			if (methodNode.name.equals("getNMSPackage")) {
				InsnList insnList = new InsnList();
				insnList.add(new LdcInsnNode(ReflectionMapping.getNMSPackage()));
				insnList.add(new InsnNode(Opcodes.ARETURN));
				methodNode.instructions = insnList;
				methodNode.tryCatchBlocks.clear();
			}
		}

		ClassWriter writer = new ClassWriter(0);
		node.accept(writer);
		return writer.toByteArray();
	}
}
