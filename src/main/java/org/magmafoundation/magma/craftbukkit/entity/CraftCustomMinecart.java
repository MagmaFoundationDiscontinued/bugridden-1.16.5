package org.magmafoundation.magma.craftbukkit.entity;

import net.minecraftforge.registries.ForgeRegistries;
import org.bukkit.craftbukkit.v1_16_R3.CraftServer;
import org.bukkit.craftbukkit.v1_16_R3.entity.CraftMinecart;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import org.magmafoundation.magma.api.ServerAPI;

import net.minecraft.entity.item.minecart.AbstractMinecartEntity;

/**
 * CraftCustomMinecart
 *
 * @author Hexeption admin@hexeption.co.uk
 * @since 23/10/2021 - 08:04 pm
 */
public class CraftCustomMinecart extends CraftMinecart {

	private final EntityType entityType;

	public CraftCustomMinecart(CraftServer server, AbstractMinecartEntity entity) {
		super(server, entity);
		this.entityType = EntityType.valueOf(ServerAPI.entityTypeMap.get(ForgeRegistries.ENTITIES.getKey(entity.getType())));
	}

	@Override
	public @NotNull EntityType getType() {
		return entityType;
	}

	@Override
	public String toString() {
		return "CraftCustomMinecart{" +
				"entityType=" + entityType +
				'}';
	}
}
