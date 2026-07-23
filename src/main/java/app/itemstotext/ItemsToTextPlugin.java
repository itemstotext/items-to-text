package app.itemstotext;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GrandExchangeOffer;
import net.runelite.api.GrandExchangeOfferState;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.events.GrandExchangeOfferChanged;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;

@Slf4j
@PluginDescriptor(
	name = "Items to Text",
	description = "Shows your items as a simple readable list you can copy",
	tags = {"items", "text", "bank", "inventory", "equipment", "grand exchange", "copy"}
)
public class ItemsToTextPlugin extends Plugin
{
	@Inject private Client client;
	@Inject private ClientThread clientThread;
	@Inject private ClientToolbar clientToolbar;
	@Inject private ItemManager itemManager;

	private final Map<Integer, String> itemNames = new HashMap<>();
	private List<ItemsState.ItemEntry> inventory = new ArrayList<>();
	private List<ItemsState.ItemEntry> equipment = new ArrayList<>();
	private List<ItemsState.ItemEntry> bank = new ArrayList<>();
	private final Map<Integer, ItemsState.OfferEntry> offers = new HashMap<>();
	private boolean inventorySpecified;
	private boolean equipmentSpecified;
	private boolean bankSpecified;
	private boolean grandExchangeSpecified;
	private ItemsToTextPanel panel;
	private NavigationButton navigationButton;

	@Override
	protected void startUp()
	{
		panel = new ItemsToTextPanel();
		navigationButton = NavigationButton.builder()
			.tooltip("Items to Text")
			.icon(createSidebarIcon())
			.priority(6)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navigationButton);
		clientThread.invokeLater(this::refreshVisibleContainers);
		log.debug("Items to Text started");
	}

	@Override
	protected void shutDown()
	{
		if (navigationButton != null)
		{
			clientToolbar.removeNavigation(navigationButton);
		}
		itemNames.clear();
		inventory.clear();
		equipment.clear();
		bank.clear();
		offers.clear();
		inventorySpecified = false;
		equipmentSpecified = false;
		bankSpecified = false;
		grandExchangeSpecified = false;
		navigationButton = null;
		panel = null;
		log.debug("Items to Text stopped");
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (panel == null) return;
		if (event.getContainerId() == InventoryID.INV)
		{
			inventory = snapshotItems(event.getItemContainer());
			inventorySpecified = true;
		}
		else if (event.getContainerId() == InventoryID.WORN)
		{
			equipment = snapshotItems(event.getItemContainer());
			equipmentSpecified = true;
		}
		else if (event.getContainerId() == InventoryID.BANK)
		{
			bank = snapshotItems(event.getItemContainer());
			bankSpecified = true;
		}
		else return;
		publishText();
	}

	@Subscribe
	public void onGrandExchangeOfferChanged(GrandExchangeOfferChanged event)
	{
		if (panel == null) return;
		offers.put(event.getSlot(), snapshotOffer(event.getSlot(), event.getOffer()));
		if (event.getOffer() != null && event.getOffer().getState() != GrandExchangeOfferState.EMPTY)
		{
			grandExchangeSpecified = true;
		}
		publishText();
	}

	@Subscribe
	public void onWidgetLoaded(WidgetLoaded event)
	{
		if (!isGrandExchangeInterface(event.getGroupId())) return;
		grandExchangeSpecified = true;
		refreshOffers();
		publishText();
	}

	static boolean isGrandExchangeInterface(int groupId)
	{
		return groupId == InterfaceID.GE_OFFERS
			|| groupId == InterfaceID.GE_OFFERS_SIDE
			|| groupId == InterfaceID.GE_COLLECT;
	}

	private void refreshVisibleContainers()
	{
		ItemContainer inventoryContainer = client.getItemContainer(InventoryID.INV);
		ItemContainer equipmentContainer = client.getItemContainer(InventoryID.WORN);
		ItemContainer bankContainer = client.getItemContainer(InventoryID.BANK);
		if (inventoryContainer != null)
		{
			inventory = snapshotItems(inventoryContainer);
			inventorySpecified = true;
		}
		if (equipmentContainer != null)
		{
			equipment = snapshotItems(equipmentContainer);
			equipmentSpecified = true;
		}
		if (bankContainer != null)
		{
			bank = snapshotItems(bankContainer);
			bankSpecified = true;
		}
		refreshOffers();
		publishText();
	}

	private void refreshOffers()
	{
		GrandExchangeOffer[] currentOffers = client.getGrandExchangeOffers();
		if (currentOffers == null) return;
		for (int slot = 0; slot < currentOffers.length; slot++)
		{
			offers.put(slot, snapshotOffer(slot, currentOffers[slot]));
		}
	}

	private List<ItemsState.ItemEntry> snapshotItems(ItemContainer container)
	{
		Map<String, Long> quantities = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		for (Item item : container.getItems())
		{
			if (item.getId() <= 0 || item.getQuantity() <= 0) continue;
			quantities.merge(itemName(item.getId()), (long) item.getQuantity(), Long::sum);
		}
		List<ItemsState.ItemEntry> snapshot = new ArrayList<>();
		quantities.forEach((name, quantity) -> snapshot.add(new ItemsState.ItemEntry(name, quantity)));
		return snapshot;
	}

	private ItemsState.OfferEntry snapshotOffer(int slot, GrandExchangeOffer offer)
	{
		GrandExchangeOfferState state = offer == null ? GrandExchangeOfferState.EMPTY : offer.getState();
		int itemId = offer == null ? -1 : offer.getItemId();
		return new ItemsState.OfferEntry(slot, itemId > 0 ? itemName(itemId) : "Empty",
			offer == null ? 0 : offer.getPrice(), offer == null ? 0 : offer.getTotalQuantity(),
			offer == null ? 0 : offer.getQuantitySold(), state);
	}

	private String itemName(int itemId)
	{
		return itemNames.computeIfAbsent(itemId, id ->
		{
			String name = itemManager.getItemComposition(id).getName();
			return name == null || name.trim().isEmpty() ? "Unknown item" : name;
		});
	}

	private void publishText()
	{
		if (panel == null) return;
		panel.setText(ItemsTextFormatter.format(new ItemsState(Instant.now(), inventorySpecified,
			equipmentSpecified, bankSpecified, grandExchangeSpecified, inventory, equipment, bank,
			new ArrayList<>(offers.values()))));
	}

	private static BufferedImage createSidebarIcon()
	{
		BufferedImage image = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		graphics.setStroke(new BasicStroke(2.25f));
		graphics.setColor(new Color(31, 34, 38));
		graphics.fillRoundRect(5, 3, 22, 27, 4, 4);
		graphics.setColor(new Color(218, 161, 61));
		graphics.drawRoundRect(5, 3, 21, 26, 4, 4);
		graphics.setColor(new Color(245, 213, 139));
		graphics.drawLine(10, 10, 22, 10);
		graphics.drawLine(10, 16, 22, 16);
		graphics.drawLine(10, 22, 19, 22);
		graphics.dispose();
		return image;
	}
}
