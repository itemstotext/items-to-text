package app.itemstotext;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.runelite.api.GrandExchangeOfferState;

final class ItemsTextFormatter
{
	private static final DateTimeFormatter DISPLAY_TIME = DateTimeFormatter
		.ofPattern("MMM d, yyyy 'at' h:mm a")
		.withLocale(Locale.ENGLISH)
		.withZone(ZoneId.systemDefault());

	private ItemsTextFormatter()
	{
	}

	static String format(ItemsState state)
	{
		StringBuilder text = new StringBuilder(512 + state.bank.size() * 24);
		text.append("Items to Text\n")
			.append("Captured: ").append(DISPLAY_TIME.format(state.capturedAt)).append("\n\n");
		appendItems(text, "Inventory", state.inventorySpecified, state.inventory);
		appendItems(text, "Equipment", state.equipmentSpecified, state.equipment);
		appendItems(text, "Bank", state.bankSpecified, state.bank);
		appendOffers(text, state.grandExchangeSpecified, state.offers);
		return text.toString().trim() + "\n";
	}

	private static void appendItems(StringBuilder text, String heading, boolean specified,
		List<ItemsState.ItemEntry> items)
	{
		text.append(heading).append(":\n");
		if (!specified)
		{
			text.append("Unspecified\n\n");
			return;
		}
		if (items.isEmpty())
		{
			text.append("Empty\n\n");
			return;
		}

		List<ItemsState.ItemEntry> sorted = new ArrayList<>(items);
		sorted.sort(Comparator.comparing((ItemsState.ItemEntry item) -> item.name, String.CASE_INSENSITIVE_ORDER));
		for (ItemsState.ItemEntry item : sorted)
		{
			text.append(clean(item.name)).append(' ').append(number(item.quantity)).append('\n');
		}
		text.append('\n');
	}

	private static void appendOffers(StringBuilder text, boolean specified, List<ItemsState.OfferEntry> offers)
	{
		text.append("Grand Exchange:\n");
		if (!specified)
		{
			text.append("Unspecified\n");
			return;
		}
		for (int slot = 0; slot < 8; slot++)
		{
			ItemsState.OfferEntry offer = findOffer(offers, slot);
			text.append("Slot ").append(slot + 1).append(": ");
			if (offer == null || offer.state == GrandExchangeOfferState.EMPTY)
			{
				text.append("Empty\n");
				continue;
			}
			text.append(status(offer.state)).append(' ').append(clean(offer.itemName)).append(' ')
				.append(number(offer.completedQuantity)).append(" of ")
				.append(number(offer.totalQuantity)).append(" at ")
				.append(number(offer.price)).append(" gp\n");
		}
	}

	private static ItemsState.OfferEntry findOffer(List<ItemsState.OfferEntry> offers, int slot)
	{
		for (ItemsState.OfferEntry offer : offers)
		{
			if (offer.slot == slot)
			{
				return offer;
			}
		}
		return null;
	}

	private static String status(GrandExchangeOfferState state)
	{
		switch (state)
		{
			case BUYING: return "Buying";
			case BOUGHT: return "Bought";
			case SELLING: return "Selling";
			case SOLD: return "Sold";
			case CANCELLED_BUY: return "Cancelled buy";
			case CANCELLED_SELL: return "Cancelled sell";
			default: return "Empty";
		}
	}

	private static String number(long value)
	{
		return String.format(Locale.US, "%,d", value);
	}

	private static String clean(String value)
	{
		return value.replace('\n', ' ').replace('\r', ' ').trim();
	}
}
