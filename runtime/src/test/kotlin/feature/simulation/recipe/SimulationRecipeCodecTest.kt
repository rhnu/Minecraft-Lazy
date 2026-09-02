package rhx.lazy.feature.simulation

import com.google.gson.JsonParser
import com.mojang.serialization.JsonOps
import io.netty.buffer.Unpooled
import net.minecraft.core.RegistryAccess
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.BlockTags
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeHolder
import net.minecraft.world.level.block.Blocks
import net.neoforged.neoforge.network.connection.ConnectionType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SimulationRecipeCodecTest {
    private val registries = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY)

    @Test
    fun `unprofiled entity uses a valid synthetic recipe id`() {
        val entityId = ResourceLocation.withDefaultNamespace("cow")
        val simulation = ResolvedSimulation.EntityProfile(entityId, null, 1200)

        assertEquals(ResourceLocation.fromNamespaceAndPath("lazy", "entity/minecraft/cow"), simulation.id)
    }

    @Test
    fun `entity batch keeps explicit item outputs and their ranges`() {
        val entityId = ResourceLocation.withDefaultNamespace("ender_dragon")
        val output = SimulationItemOutput(ItemStack(Items.DRAGON_BREATH), 0.1f, 2, 4)
        val recipe =
            EntitySimulationRecipe(
                entityId,
                itemOutputs = listOf(output),
            )
        val holder = RecipeHolder(ResourceLocation.fromNamespaceAndPath("lazy_test", "entity/ender_dragon"), recipe)
        val simulation = ResolvedSimulation.EntityProfile(entityId, holder, 1200)

        val batch = SimulationBatch.from(simulation, 3) as SimulationBatch.Entity
        val decodedOutput = batch.itemOutputs.single()

        assertEquals(3L, batch.remaining)
        assertEquals(Items.DRAGON_BREATH, decodedOutput.stack.item)
        assertEquals(0.1f, decodedOutput.chance)
        assertEquals(2..4, decodedOutput.minRolls..decodedOutput.maxRolls)
    }

    @Test
    fun `item output codec round trips ranges`() {
        val output = SimulationItemOutput(ItemStack(Items.DIAMOND, 2), 0.25f, 3, 7)
        val encoded =
            SimulationItemOutput.CODEC
                .codec()
                .encodeStart(JsonOps.INSTANCE, output)
                .result()
                .orElseThrow()
        val decoded =
            SimulationItemOutput.CODEC
                .codec()
                .parse(JsonOps.INSTANCE, encoded)
                .result()
                .orElseThrow()

        assertEquals(2, decoded.stack.count)
        assertEquals(0.25f, decoded.chance)
        assertEquals(3..7, decoded.minRolls..decoded.maxRolls)
    }

    @Test
    fun `tool requirement codecs preserve item and block tag variants`() {
        val context = registries.createSerializationContext(JsonOps.INSTANCE)
        val requirements =
            listOf(
                SimulationToolRequirement.Item(Ingredient.of(Items.SHEARS)),
                SimulationToolRequirement.BlockTag(BlockTags.LOGS),
            )

        val decoded =
            requirements.map { requirement ->
                val encoded =
                    SimulationToolRequirement.CODEC
                        .encodeStart(context, requirement)
                        .result()
                        .orElseThrow()
                SimulationToolRequirement.CODEC
                    .parse(context, encoded)
                    .result()
                    .orElseThrow()
            }

        assertTrue(decoded[0] is SimulationToolRequirement.Item)
        assertEquals(BlockTags.LOGS, (decoded[1] as SimulationToolRequirement.BlockTag).tag)
    }

    @Test
    fun `omitted item recipe group uses the default and explicit group is preserved`() {
        val context = registries.createSerializationContext(JsonOps.INSTANCE)
        val defaultGroupJson =
            JsonParser.parseString(
                """{"input":{"item":"minecraft:wheat_seeds"},"item_outputs":[{"stack":{"id":"minecraft:wheat"}}]}""",
            )
        val defaultGroupRecipe =
            ItemSimulationRecipe.CODEC
                .codec()
                .parse(context, defaultGroupJson)
                .result()
                .orElseThrow()
        assertEquals(SimulationRecipeGroups.ITEM, defaultGroupRecipe.group)

        val customGroup = ResourceLocation.fromNamespaceAndPath("lazy_test", "food_crops")
        val recipe =
            ItemSimulationRecipe(
                Ingredient.of(Items.WHEAT_SEEDS),
                itemOutputs = listOf(SimulationItemOutput(ItemStack(Items.WHEAT))),
                group = customGroup,
            )
        val encoded =
            ItemSimulationRecipe.CODEC
                .codec()
                .encodeStart(context, recipe)
                .result()
                .orElseThrow()
        val decoded =
            ItemSimulationRecipe.CODEC
                .codec()
                .parse(context, encoded)
                .result()
                .orElseThrow()
        assertEquals(customGroup, decoded.group)
    }

    @Test
    fun `item recipe stream preserves tools block loot and group`() {
        val group = ResourceLocation.fromNamespaceAndPath("lazy_test", "orchards")
        val recipe =
            ItemSimulationRecipe(
                Ingredient.of(Items.OAK_SAPLING),
                priority = 40,
                itemOutputs = listOf(SimulationItemOutput(ItemStack(Items.APPLE))),
                tools = listOf(SimulationToolRequirement.Item(Ingredient.of(Items.SHEARS))),
                blockLootOutputs = listOf(SimulationBlockLootOutput(Blocks.OAK_LEAVES.defaultBlockState(), chance = 0.5f, maxRolls = 3)),
                group = group,
            )
        val buffer = RegistryFriendlyByteBuf(Unpooled.buffer(), registries, ConnectionType.NEOFORGE)

        try {
            ItemSimulationRecipe.STREAM_CODEC.encode(buffer, recipe)
            val decoded = ItemSimulationRecipe.STREAM_CODEC.decode(buffer)
            assertEquals(group, decoded.group)
            assertEquals(40, decoded.priority)
            assertEquals(1, decoded.tools.size)
            assertEquals(0.5f, decoded.blockLootOutputs.single().chance)
            assertEquals(3, decoded.blockLootOutputs.single().maxRolls)
        } finally {
            buffer.release()
        }
    }

    @Test
    fun `invalid output probability and range are rejected`() {
        assertTrue(runCatching { SimulationItemOutput(ItemStack(Items.DIAMOND), 1.1f) }.exceptionOrNull() is IllegalArgumentException)
        assertTrue(
            runCatching {
                SimulationItemOutput(ItemStack(Items.DIAMOND), minRolls = 4, maxRolls = 3)
            }.exceptionOrNull() is IllegalArgumentException,
        )
    }

    @Test
    fun `batch snapshots recipe outputs instead of retaining the recipe holder`() {
        val original = SimulationItemOutput(ItemStack(Items.DIAMOND), maxRolls = 2)
        val simulation =
            ResolvedSimulation.Item(
                ResourceLocation.fromNamespaceAndPath("lazy_test", "snapshot"),
                1200,
                listOf(original),
                emptyList(),
            )

        val batch = SimulationBatch.from(simulation, 4) as SimulationBatch.Item
        original.stack.count = 42

        assertEquals(
            1,
            batch.itemOutputs
                .single()
                .stack.count,
        )
        assertEquals(4, batch.remaining)
    }

    @Test
    fun `entity profiles reject more outputs than the JEI grid can display`() {
        val displays = List(MAX_OUTPUT_ENTRIES) { ItemStack(Items.DIAMOND) }

        assertTrue(
            runCatching {
                EntitySimulationRecipe(
                    ResourceLocation.withDefaultNamespace("cow"),
                    itemOutputs = listOf(SimulationItemOutput(ItemStack(Items.EMERALD))),
                    displayItemOutputs = displays,
                )
            }.exceptionOrNull() is IllegalArgumentException,
        )
    }

    @Test
    fun `item batch persists block loot descriptions`() {
        val original =
            SimulationBatch.Item(
                emptyList(),
                emptyList(),
                listOf(
                    SimulationBlockLootOutput(
                        Blocks.WHEAT.defaultBlockState(),
                        listOf(ItemStack(Items.WHEAT)),
                        ItemStack(Items.SHEARS),
                        0.4f,
                        2,
                        5,
                    ),
                ),
                3,
            )

        val restored = requireNotNull(SimulationBatch.parse(registries, original.save(registries))) as SimulationBatch.Item

        assertEquals(
            Blocks.WHEAT,
            restored.blockLootOutputs
                .single()
                .state.block,
        )
        assertEquals(
            Items.WHEAT,
            restored.blockLootOutputs
                .single()
                .displayItems
                .single()
                .item,
        )
        assertEquals(
            Items.SHEARS,
            restored.blockLootOutputs
                .single()
                .tool.item,
        )
        assertEquals(0.4f, restored.blockLootOutputs.single().chance)
        assertEquals(2..5, restored.blockLootOutputs.single().minRolls..restored.blockLootOutputs.single().maxRolls)
        assertEquals(3, restored.remaining)
    }

    @Test
    fun `automatic snapshot stream codec preserves runtime and display outputs`() {
        val payload =
            AutomaticSimulationSnapshotPayload(
                listOf(
                    AutomaticSimulationDisplay(
                        ItemStack(Items.WHEAT_SEEDS),
                        ResolvedSimulation.Item(
                            ResourceLocation.fromNamespaceAndPath("lazy", "automatic/crop/minecraft/wheat"),
                            600,
                            listOf(SimulationItemOutput(ItemStack(Items.DIAMOND), 0.25f, 2, 4)),
                            emptyList(),
                            listOf(
                                SimulationBlockLootOutput(
                                    Blocks.WHEAT.defaultBlockState(),
                                    listOf(ItemStack(Items.WHEAT), ItemStack(Items.WHEAT_SEEDS)),
                                    ItemStack(Items.SHEARS),
                                ),
                            ),
                            group = ResourceLocation.fromNamespaceAndPath("lazy_test", "snapshot_group"),
                            priority = 42,
                        ),
                    ),
                ),
            )
        val buffer = RegistryFriendlyByteBuf(Unpooled.buffer(), registries, ConnectionType.NEOFORGE)

        try {
            AutomaticSimulationSnapshotPayload.STREAM_CODEC.encode(buffer, payload)
            val decoded = AutomaticSimulationSnapshotPayload.STREAM_CODEC.decode(buffer)
            val display = decoded.displays.single()
            assertEquals(Items.WHEAT_SEEDS, display.input.item)
            assertEquals(600, display.simulation.duration)
            assertEquals(ResourceLocation.fromNamespaceAndPath("lazy_test", "snapshot_group"), display.simulation.group)
            assertEquals(42, display.simulation.priority)
            assertEquals(
                0.25f,
                display.simulation.itemOutputs
                    .single()
                    .chance,
            )
            assertEquals(
                listOf(Items.WHEAT, Items.WHEAT_SEEDS),
                display.simulation.blockLootOutputs
                    .single()
                    .displayItems
                    .map { it.item },
            )
            assertEquals(
                Items.SHEARS,
                display.simulation.blockLootOutputs
                    .single()
                    .tool.item,
            )
        } finally {
            buffer.release()
        }
    }
}
