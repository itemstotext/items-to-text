package app.itemstotext;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import net.runelite.api.GrandExchangeOfferState;
import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class ItemsTextFormatterTest
{
	@Test
	public void buildsReadableNameOnlyList()
	{
		ItemsState state = new ItemsState(
			Instant.parse("2026-07-23T12:00:00Z"), true, true, false, true,
			Arrays.asList(new ItemsState.ItemEntry("Shark", 12), new ItemsState.ItemEntry("Coins", 125000)),
			Collections.singletonList(new ItemsState.ItemEntry("Abyssal whip", 1)),
			Collections.emptyList(),
			Collections.singletonList(new ItemsState.OfferEntry(0, "Abyssal whip", 1650000, 8, 3,
				GrandExchangeOfferState.BUYING)));

		String text = ItemsTextFormatter.format(state);
		assertTrue(text.startsWith("Items to Text\nCaptured: "));
		assertTrue(text.contains("Inventory:\nCoins 125,000\nShark 12"));
		assertTrue(text.contains("Equipment:\nAbyssal whip 1"));
		assertTrue(text.contains("Bank:\nUnspecified"));
		assertTrue(text.contains("Grand Exchange:\nSlot 1: Buying Abyssal whip 3 of 8 at 1,650,000 gp"));
		assertTrue(!text.matches("(?s).*\\b4151\\b.*"));
	}
}
