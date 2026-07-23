package app.itemstotext;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.runelite.api.GrandExchangeOfferState;

final class ItemsState
{
	static final class ItemEntry
	{
		final String name;
		final long quantity;

		ItemEntry(String name, long quantity)
		{
			this.name = name;
			this.quantity = quantity;
		}
	}

	static final class OfferEntry
	{
		final int slot;
		final String itemName;
		final int price;
		final int totalQuantity;
		final int completedQuantity;
		final GrandExchangeOfferState state;

		OfferEntry(int slot, String itemName, int price, int totalQuantity,
			int completedQuantity, GrandExchangeOfferState state)
		{
			this.slot = slot;
			this.itemName = itemName;
			this.price = price;
			this.totalQuantity = totalQuantity;
			this.completedQuantity = completedQuantity;
			this.state = state;
		}
	}

	final Instant capturedAt;
	final boolean inventorySpecified;
	final boolean equipmentSpecified;
	final boolean bankSpecified;
	final boolean grandExchangeSpecified;
	final List<ItemEntry> inventory;
	final List<ItemEntry> equipment;
	final List<ItemEntry> bank;
	final List<OfferEntry> offers;

	ItemsState(Instant capturedAt, boolean inventorySpecified, boolean equipmentSpecified,
		boolean bankSpecified, boolean grandExchangeSpecified, List<ItemEntry> inventory,
		List<ItemEntry> equipment, List<ItemEntry> bank, List<OfferEntry> offers)
	{
		this.capturedAt = capturedAt;
		this.inventorySpecified = inventorySpecified;
		this.equipmentSpecified = equipmentSpecified;
		this.bankSpecified = bankSpecified;
		this.grandExchangeSpecified = grandExchangeSpecified;
		this.inventory = immutableCopy(inventory);
		this.equipment = immutableCopy(equipment);
		this.bank = immutableCopy(bank);
		this.offers = immutableCopy(offers);
	}

	private static <T> List<T> immutableCopy(List<T> values)
	{
		return Collections.unmodifiableList(new ArrayList<>(values));
	}
}
