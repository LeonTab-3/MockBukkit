package org.mockbukkit.mockbukkit.entity;

import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Camel;
import org.bukkit.entity.Cow;
import org.bukkit.entity.Donkey;
import org.bukkit.entity.HappyGhast;
import org.bukkit.entity.Horse;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Strider;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockbukkit.mockbukkit.MockBukkitExtension;
import org.mockbukkit.mockbukkit.MockBukkitInject;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.world.WorldMock;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockBukkitExtension.class)
class CanUseEquipmentSlotTest
{

	@MockBukkitInject
	private ServerMock server;
	private WorldMock world;

	@BeforeEach
	void setUp()
	{
		world = server.addSimpleWorld("world");
	}

	private <T extends LivingEntity> T spawn(Class<T> type)
	{
		return world.spawn(world.getSpawnLocation(), type);
	}

	@Test
	void livingEntity_CanUseEverySlot()
	{
		Cow cow = spawn(Cow.class);

		for (EquipmentSlot slot : EquipmentSlot.values())
		{
			assertTrue(cow.canUseEquipmentSlot(slot), slot.name());
		}
	}

	@Test
	void armorStand_CannotUseBodySaddleOrDisabledSlot()
	{
		ArmorStand armorStand = spawn(ArmorStand.class);
		armorStand.addDisabledSlots(EquipmentSlot.HEAD);

		assertFalse(armorStand.canUseEquipmentSlot(EquipmentSlot.BODY));
		assertFalse(armorStand.canUseEquipmentSlot(EquipmentSlot.SADDLE));
		assertFalse(armorStand.canUseEquipmentSlot(EquipmentSlot.HEAD));
		assertTrue(armorStand.canUseEquipmentSlot(EquipmentSlot.CHEST));
	}

	@Test
	void donkeyAndCamel_NeedTamingForSaddle()
	{
		for (AbstractHorse mount : new AbstractHorse[]{ spawn(Donkey.class), spawn(Camel.class) })
		{
			assertFalse(mount.canUseEquipmentSlot(EquipmentSlot.SADDLE), mount.getType().name());

			mount.setTamed(true);

			assertTrue(mount.canUseEquipmentSlot(EquipmentSlot.SADDLE), mount.getType().name());
		}
	}

	@Test
	void horse_CanUseSaddleWhileUntamed()
	{
		assertTrue(spawn(Horse.class).canUseEquipmentSlot(EquipmentSlot.SADDLE));
	}

	@Test
	void pigAndStrider_BabyCannotUseSaddle()
	{
		assertSlotNeedsAdult(spawn(Pig.class), EquipmentSlot.SADDLE);
		assertSlotNeedsAdult(spawn(Strider.class), EquipmentSlot.SADDLE);
	}

	@Test
	void happyGhast_BabyCannotUseBody()
	{
		assertSlotNeedsAdult(spawn(HappyGhast.class), EquipmentSlot.BODY);
	}

	private <T extends LivingEntity & Ageable> void assertSlotNeedsAdult(T entity, EquipmentSlot slot)
	{
		entity.setAdult();
		assertTrue(entity.canUseEquipmentSlot(slot), entity.getType().name());

		entity.setBaby();
		assertFalse(entity.canUseEquipmentSlot(slot), entity.getType().name());
		assertTrue(entity.canUseEquipmentSlot(EquipmentSlot.HEAD), entity.getType().name());
	}

}
