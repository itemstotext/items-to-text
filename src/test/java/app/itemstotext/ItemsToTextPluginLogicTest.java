package app.itemstotext;

import net.runelite.api.gameval.InterfaceID;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ItemsToTextPluginLogicTest
{
	@Test
	public void recognizesEveryGrandExchangeView()
	{
		assertTrue(ItemsToTextPlugin.isGrandExchangeInterface(InterfaceID.GE_OFFERS));
		assertTrue(ItemsToTextPlugin.isGrandExchangeInterface(InterfaceID.GE_OFFERS_SIDE));
		assertTrue(ItemsToTextPlugin.isGrandExchangeInterface(InterfaceID.GE_COLLECT));
		assertFalse(ItemsToTextPlugin.isGrandExchangeInterface(InterfaceID.BANKMAIN));
	}
}
