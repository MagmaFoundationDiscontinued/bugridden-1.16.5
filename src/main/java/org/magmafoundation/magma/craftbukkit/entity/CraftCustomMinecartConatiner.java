package org.magmafoundation.magma.craftbukkit.entity;

import org.bukkit.craftbukkit.v1_16_R3.CraftServer;
import org.bukkit.craftbukkit.v1_16_R3.entity.CraftMinecartContainer;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;

import net.minecraft.entity.item.minecart.AbstractMinecartEntity;

/**
 * CraftCustomMinecartConatiner
 *
 * @author Hexeption admin@hexeption.co.uk
 * @since 23/10/2021 - 08:12 pm
 */
public class CraftCustomMinecartConatiner extends CraftMinecartContainer {

	private final EntityType entityType;

	public CraftCustomMinecartConatiner(CraftServer server, AbstractMinecartEntity entity) {
		super(server, entity);
		this.entityType = entity.getBukkitEntity().getType();
	}

	@Override
	public @NotNull EntityType getType() {
		return entityType;
	}

	@Override
	public String toString() {
		return "CraftCustomMinecartConatiner{" +
				"entityType=" + entityType +
				'}';
	}
}
