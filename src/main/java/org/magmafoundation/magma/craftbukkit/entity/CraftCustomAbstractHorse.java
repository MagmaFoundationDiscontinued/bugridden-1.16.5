package org.magmafoundation.magma.craftbukkit.entity;

import net.minecraft.entity.passive.horse.AbstractHorseEntity;
import net.minecraftforge.registries.ForgeRegistries;
import org.bukkit.craftbukkit.v1_16_R3.CraftServer;
import org.bukkit.craftbukkit.v1_16_R3.entity.CraftAbstractHorse;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Horse;
import org.magmafoundation.magma.api.ServerAPI;

/**
 * CraftCustomAbstractHorse
 *
 * @author Hexeption admin@hexeption.co.uk
 * @since 02/06/2022 - 10:41 pm
 */
public class CraftCustomAbstractHorse extends CraftAbstractHorse {

    public CraftCustomAbstractHorse(CraftServer server, AbstractHorseEntity entity) {
        super(server, entity);
    }

    @Override
    public EntityType getType() {
        return EntityType.HORSE_MODDED;
    }

    @Override
    public Horse.Variant getVariant() {
        return Horse.Variant.MODDED;
    }
}
