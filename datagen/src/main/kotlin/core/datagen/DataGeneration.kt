package rhx.lazy.core.datagen

import net.minecraft.core.HolderLookup
import net.minecraft.core.RegistrySetBuilder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.loot.LootTableProvider
import net.minecraft.data.loot.packs.VanillaBlockLoot
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.data.recipes.RecipeProvider
import net.minecraft.data.recipes.ShapedRecipeBuilder
import net.minecraft.tags.ItemTags
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.neoforged.neoforge.client.model.generators.BlockStateProvider
import net.neoforged.neoforge.client.model.generators.ItemModelProvider
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider
import net.neoforged.neoforge.common.data.ExistingFileHelper
import net.neoforged.neoforge.common.data.LanguageProvider
import net.neoforged.neoforge.data.event.GatherDataEvent
import rhx.lazy.MOD_ID
import rhx.lazy.core.material.MaterialForms
import rhx.lazy.export.DataGenExports
import rhx.lazy.integration.annotation.LazyDataGenContribution
import java.util.concurrent.CompletableFuture

@LazyDataGenContribution(integrationId = "runtime")
internal object DataGeneration {
    fun gatherData(event: GatherDataEvent) {
        val generator = event.generator
        val output = generator.packOutput
        val helper = event.existingFileHelper
        val lookup = event.lookupProvider

        generator.addProvider(event.includeServer(), Recipes(output, lookup))
        generator.addProvider(event.includeServer(), LootTables(output, lookup))
        generator.addProvider(
            event.includeServer(),
            DatapackBuiltinEntriesProvider(
                output,
                lookup,
                RegistrySetBuilder()
                    .add(Registries.BIOME, DataGenExports::bootstrapVoidBiome)
                    .add(Registries.DIMENSION_TYPE, DataGenExports::bootstrapVoidDimensionType)
                    .add(Registries.LEVEL_STEM, DataGenExports::bootstrapVoidLevelStem)
                    .add(MaterialForms.REGISTRY_KEY, MaterialForms::bootstrap),
                setOf(MOD_ID),
            ),
        )

        generator.addProvider(event.includeClient(), BlockStates(output, helper))
        generator.addProvider(event.includeClient(), ItemModels(output, helper))
        generator.addProvider(event.includeClient(), EnglishLanguage(output))
        generator.addProvider(event.includeClient(), ChineseLanguage(output))
    }

    private class Recipes(
        output: PackOutput,
        lookup: CompletableFuture<HolderLookup.Provider>,
    ) : RecipeProvider(output, lookup) {
        override fun buildRecipes(output: RecipeOutput) {
            ShapedRecipeBuilder
                .shaped(RecipeCategory.BUILDING_BLOCKS, DataGenExports.machineCasingItem())
                .pattern("III")
                .pattern("IRI")
                .pattern("III")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_redstone_dust", has(Tags.Items.DUSTS_REDSTONE))
                .save(output)
            ShapedRecipeBuilder
                .shaped(RecipeCategory.MISC, DataGenExports.bufferItem())
                .pattern(" C ")
                .pattern("IMI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('C', Items.CHEST)
                .define('M', DataGenExports.machineCasingItem())
                .unlockedBy("has_machine_casing", has(DataGenExports.machineCasingItem()))
                .save(output)
            ShapedRecipeBuilder
                .shaped(RecipeCategory.MISC, DataGenExports.configurationCardItem())
                .pattern(" R ")
                .pattern("PCP")
                .pattern(" R ")
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('P', Items.PAPER)
                .define('C', Items.COMPARATOR)
                .unlockedBy("has_comparator", has(Items.COMPARATOR))
                .save(output)
            ShapedRecipeBuilder
                .shaped(RecipeCategory.MISC, DataGenExports.modularConfiguratorItem())
                .pattern(" G ")
                .pattern("RCR")
                .pattern(" B ")
                .define('G', Tags.Items.INGOTS_GOLD)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('C', DataGenExports.configurationCardItem())
                .define('B', Items.CHEST)
                .unlockedBy("has_configuration_card", has(DataGenExports.configurationCardItem()))
                .save(output)
            ShapedRecipeBuilder
                .shaped(RecipeCategory.MISC, DataGenExports.teleporterItem())
                .pattern("EEE")
                .pattern("EAE")
                .pattern("EEE")
                .define('E', Tags.Items.ENDER_PEARLS)
                .define('A', ItemTags.ANVIL)
                .unlockedBy("has_ender_pearl", has(Tags.Items.ENDER_PEARLS))
                .save(output)
            ShapedRecipeBuilder
                .shaped(RecipeCategory.MISC, DataGenExports.energyBatteryItem())
                .pattern("IRI")
                .pattern("IGI")
                .pattern("IRI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('G', Tags.Items.STORAGE_BLOCKS_GOLD)
                .define('R', Tags.Items.STORAGE_BLOCKS_REDSTONE)
                .unlockedBy("has_gold_block", has(Tags.Items.STORAGE_BLOCKS_GOLD))
                .save(output)
            ShapedRecipeBuilder
                .shaped(RecipeCategory.MISC, DataGenExports.eternalBatteryItem())
                .pattern("SBS")
                .pattern("BEB")
                .pattern("SBS")
                .define('S', Items.NETHER_STAR)
                .define('B', Items.NETHERITE_BLOCK)
                .define('E', DataGenExports.energyBatteryItem())
                .unlockedBy("has_energy_battery", has(DataGenExports.energyBatteryItem()))
                .save(output)
            ShapedRecipeBuilder
                .shaped(RecipeCategory.MISC, DataGenExports.energySourceItem())
                .pattern(" B ")
                .pattern("GMG")
                .define('G', Tags.Items.DUSTS_GLOWSTONE)
                .define('B', DataGenExports.energyBatteryItem())
                .define('M', DataGenExports.machineCasingItem())
                .unlockedBy("has_machine_casing", has(DataGenExports.machineCasingItem()))
                .save(output)
            ShapedRecipeBuilder
                .shaped(RecipeCategory.MISC, DataGenExports.repairerItem())
                .pattern(" A ")
                .pattern("CMC")
                .define('A', ItemTags.ANVIL)
                .define('C', Tags.Items.INGOTS_COPPER)
                .define('M', DataGenExports.machineCasingItem())
                .unlockedBy("has_machine_casing", has(DataGenExports.machineCasingItem()))
                .save(output)
            ShapedRecipeBuilder
                .shaped(RecipeCategory.MISC, DataGenExports.replicatorItem())
                .pattern(" C ")
                .pattern("LMW")
                .define('L', Items.LAVA_BUCKET)
                .define('W', Items.WATER_BUCKET)
                .define('C', Items.CHEST)
                .define('M', DataGenExports.machineCasingItem())
                .unlockedBy("has_machine_casing", has(DataGenExports.machineCasingItem()))
                .save(output)
            ShapedRecipeBuilder
                .shaped(RecipeCategory.MISC, DataGenExports.shaperItem())
                .pattern(" S ")
                .pattern("GMG")
                .define('S', Items.STONECUTTER)
                .define('G', Tags.Items.INGOTS_GOLD)
                .define('M', DataGenExports.machineCasingItem())
                .unlockedBy("has_machine_casing", has(DataGenExports.machineCasingItem()))
                .save(output)
            ShapedRecipeBuilder
                .shaped(RecipeCategory.MISC, DataGenExports.processingCoreT1())
                .pattern("CRC")
                .pattern("RBR")
                .pattern("CRC")
                .define('C', Tags.Items.INGOTS_COPPER)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('B', Tags.Items.STORAGE_BLOCKS_REDSTONE)
                .unlockedBy("has_redstone", has(Tags.Items.DUSTS_REDSTONE))
                .save(output)
            ShapedRecipeBuilder
                .shaped(RecipeCategory.MISC, DataGenExports.processingCoreT2())
                .pattern("IGI")
                .pattern("GTG")
                .pattern("IGI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('G', Tags.Items.INGOTS_GOLD)
                .define('T', DataGenExports.processingCoreT1())
                .unlockedBy("has_t1_core", has(DataGenExports.processingCoreT1()))
                .save(output)
            ShapedRecipeBuilder
                .shaped(RecipeCategory.MISC, DataGenExports.processingCoreT3())
                .pattern("EDE")
                .pattern("DTD")
                .pattern("EDE")
                .define('E', Tags.Items.GEMS_EMERALD)
                .define('D', Tags.Items.GEMS_DIAMOND)
                .define('T', DataGenExports.processingCoreT2())
                .unlockedBy("has_t2_core", has(DataGenExports.processingCoreT2()))
                .save(output)
            ShapedRecipeBuilder
                .shaped(RecipeCategory.MISC, DataGenExports.processingCoreT4())
                .pattern("SNS")
                .pattern("NTN")
                .pattern("SNS")
                .define('S', Items.NETHERITE_SCRAP)
                .define('N', Tags.Items.INGOTS_NETHERITE)
                .define('T', DataGenExports.processingCoreT3())
                .unlockedBy("has_t3_core", has(DataGenExports.processingCoreT3()))
                .save(output)
            ShapedRecipeBuilder
                .shaped(RecipeCategory.MISC, DataGenExports.processingCoreT5())
                .pattern("CNC")
                .pattern("NTN")
                .pattern("CNC")
                .define('C', Items.END_CRYSTAL)
                .define('N', Items.NETHER_STAR)
                .define('T', DataGenExports.processingCoreT4())
                .unlockedBy("has_t4_core", has(DataGenExports.processingCoreT4()))
                .save(output)
            ShapedRecipeBuilder
                .shaped(RecipeCategory.MISC, DataGenExports.simulationItem())
                .pattern(" C ")
                .pattern("RMR")
                .define('C', Items.CAULDRON)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('M', DataGenExports.machineCasingItem())
                .unlockedBy("has_machine_casing", has(DataGenExports.machineCasingItem()))
                .save(output)
            ShapedRecipeBuilder
                .shaped(RecipeCategory.MISC, DataGenExports.dataModelItem())
                .pattern(" Q ")
                .pattern("PRP")
                .pattern(" Q ")
                .define('P', Items.PAPER)
                .define('Q', Tags.Items.GEMS_QUARTZ)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_quartz", has(Tags.Items.GEMS_QUARTZ))
                .save(output)
            DataGenExports.buildSimulationRecipes(output)
        }
    }

    private class ItemModels(
        output: PackOutput,
        helper: net.neoforged.neoforge.common.data.ExistingFileHelper,
    ) : ItemModelProvider(output, MOD_ID, helper) {
        override fun registerModels() {
            withExistingParent("machine_casing", modLoc("block/machine_casing"))
            withExistingParent("configuration_card", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/icon/configuration_card"))
            withExistingParent("modular_configurator", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/icon/modular_configurator"))
            withExistingParent("buffer", modLoc("block/buffer"))
            withExistingParent("teleporter", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/icon/teleporter"))
            withExistingParent("energy_battery", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/icon/energy_battery"))
            withExistingParent("eternal_battery", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/icon/eternal_battery"))
            withExistingParent("energy_source", modLoc("block/energy_source"))
            withExistingParent("replicator", modLoc("block/replicator"))
            withExistingParent("repairer", modLoc("block/repairer"))
            withExistingParent("shaper", modLoc("block/shaper"))
            withExistingParent("simulation_chamber", modLoc("block/simulation_chamber"))
            withExistingParent("data_model", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/icon/data_model"))
            withExistingParent("processing_core_t1", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/icon/processing_core_t1"))
            withExistingParent("processing_core_t2", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/icon/processing_core_t2"))
            withExistingParent("processing_core_t3", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/icon/processing_core_t3"))
            withExistingParent("processing_core_t4", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/icon/processing_core_t4"))
            withExistingParent("processing_core_t5", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/icon/processing_core_t5"))
        }
    }

    private class BlockStates(
        output: PackOutput,
        helper: net.neoforged.neoforge.common.data.ExistingFileHelper,
    ) : BlockStateProvider(output, MOD_ID, helper) {
        override fun registerStatesAndModels() {
            simpleBlock(
                DataGenExports.machineCasingBlock(),
                models().cubeAll("machine_casing", modLoc("block/machine/bottom")),
            )
            simpleBlock(
                DataGenExports.encapsulatedSpaceWallBlock(),
                models()
                    .cubeAll("encapsulated_space_wall", modLoc("block/encapsulated_space_wall"))
                    .renderType("minecraft:translucent"),
            )
            simpleBlock(
                DataGenExports.encapsulatedSpaceFrameBlock(),
                models().cubeAll("encapsulated_space_frame", modLoc("block/encapsulated_space_frame")),
            )
            machineBlock(DataGenExports.bufferBlock())
            machineBlock(DataGenExports.energySourceBlock())
            machineBlock(DataGenExports.replicatorBlock())
            machineBlock(DataGenExports.repairerBlock())
            machineBlock(DataGenExports.shaperBlock())
            machineBlock(DataGenExports.simulationBlock())
        }

        private fun machineBlock(
            block: Block,
            overlayName: String = BuiltInRegistries.BLOCK.getKey(block).path,
        ) {
            val name = BuiltInRegistries.BLOCK.getKey(block).path
            val model =
                models().orientableMachineModel(
                    name = name,
                    bottom = modLoc("block/machine/bottom"),
                    side = modLoc("block/machine/side"),
                    top = modLoc("block/machine/top"),
                    overlay = modLoc("block/overlay/$overlayName"),
                )
            horizontalBlock(block, model)
        }
    }

    private class LootTables(
        output: PackOutput,
        lookup: CompletableFuture<HolderLookup.Provider>,
    ) : LootTableProvider(
            output,
            emptySet(),
            listOf(SubProviderEntry(::BlockLoot, LootContextParamSets.BLOCK)),
            lookup,
        ) {
        private class BlockLoot(
            registries: HolderLookup.Provider,
        ) : VanillaBlockLoot(registries) {
            override fun generate() {
                // Machines hand out their own drops in MachineBlock.onRemove so that stored contents
                // ride along; only the plain casing goes through a loot table.
                dropSelf(DataGenExports.machineCasingBlock())
                add(DataGenExports.bufferBlock(), noDrop())
                add(DataGenExports.energySourceBlock(), noDrop())
                add(DataGenExports.replicatorBlock(), noDrop())
                add(DataGenExports.repairerBlock(), noDrop())
                add(DataGenExports.shaperBlock(), noDrop())
                add(DataGenExports.simulationBlock(), noDrop())
                add(DataGenExports.encapsulatedSpaceWallBlock(), noDrop())
                add(DataGenExports.encapsulatedSpaceFrameBlock(), noDrop())
            }

            override fun getKnownBlocks(): MutableIterable<Block> =
                mutableListOf(
                    DataGenExports.machineCasingBlock(),
                    DataGenExports.bufferBlock(),
                    DataGenExports.energySourceBlock(),
                    DataGenExports.replicatorBlock(),
                    DataGenExports.repairerBlock(),
                    DataGenExports.shaperBlock(),
                    DataGenExports.simulationBlock(),
                    DataGenExports.encapsulatedSpaceWallBlock(),
                    DataGenExports.encapsulatedSpaceFrameBlock(),
                )
        }
    }

    private class EnglishLanguage(
        output: PackOutput,
    ) : LanguageProvider(output, MOD_ID, "en_us") {
        override fun addTranslations() {
            addBlock({ DataGenExports.machineCasingBlock() }, "Machine Casing")
            addItem({ DataGenExports.configurationCardItem() }, "Configuration Card")
            addItem({ DataGenExports.modularConfiguratorItem() }, "Modular Configurator")
            addBlock({ DataGenExports.bufferBlock() }, "Buffer")
            addBlock({ DataGenExports.energySourceBlock() }, "Energy Source")
            addBlock({ DataGenExports.replicatorBlock() }, "Replicator")
            addBlock({ DataGenExports.repairerBlock() }, "Repairer")
            addBlock({ DataGenExports.shaperBlock() }, "Shaper")
            addBlock({ DataGenExports.simulationBlock() }, "Simulation Chamber")
            add("tooltip.lazy.shaper.contents", "Contains stored shaping materials")
            add("gui.lazy.shaper.sample", "Sample")
            add("gui.lazy.shaper.input", "Input")
            add("gui.lazy.shaper.output", "Output")
            add("gui.lazy.shaper.sample.empty", "Show the machine the form to make")
            add("gui.lazy.shaper.sample.unknown", "The selected sample is no longer a known material form")
            add("gui.lazy.shaper.sample.selected", "Target: %s")
            add("gui.lazy.shaper.sample.unavailable", "%s is unavailable for the loaded material")
            add("gui.lazy.shaper.conversion", "%s × %s → %s × %s")
            add("jei.lazy.shaping", "Material Shaping")
            add("jei.lazy.shaping.sample", "Use this form as the sample")
            add("lazy.material", "Material Forms")
            add("lazy.material.desc", "Shared material-form selection settings")
            add("lazy.material.modPriority", "Material mod priority")
            add("material_form.lazy.nugget", "Nugget")
            add("material_form.lazy.ingot", "Ingot")
            add("material_form.lazy.gem", "Gem")
            add("material_form.lazy.dust", "Dust")
            add("material_form.lazy.raw_material", "Raw Material")
            add("material_form.lazy.plate", "Plate")
            add("material_form.lazy.rod", "Rod")
            add("material_form.lazy.wire", "Wire")
            add("material_form.lazy.gear", "Gear")
            add("material_form.lazy.storage_block", "Storage Block")
            add("material_form.lazy.raw_storage_block", "Raw Storage Block")
            addItem({ DataGenExports.dataModelItem() }, "Data Model")
            addItem({ DataGenExports.processingCoreT1() }, "Processing Core T1")
            addItem({ DataGenExports.processingCoreT2() }, "Processing Core T2")
            addItem({ DataGenExports.processingCoreT3() }, "Processing Core T3")
            addItem({ DataGenExports.processingCoreT4() }, "Processing Core T4")
            addItem({ DataGenExports.processingCoreT5() }, "Processing Core T5")
            add("tooltip.lazy.data_model.blank", "Unbound — use on a living entity")
            add("tooltip.lazy.data_model.bound", "Bound to %s — sneak-use to clear")
            add("tooltip.lazy.simulation_chamber.contents", "Contains stored simulation data")
            add("gui.lazy.simulation_chamber.pending", "Waiting to commit a generated result")
            add("gui.lazy.machine.output_types_full", "Output resource types are full")
            add("gui.lazy.machine.network_unknown", "Network result unknown — output paused")
            add("gui.lazy.simulation_chamber.output_multiplier", "Output multiplier: ×%s")
            add("gui.lazy.simulation_chamber.speed_multiplier", "Speed multiplier: ×%s")
            add("jei.lazy.item_simulation", "Item Simulation")
            add("jei.lazy.entity_simulation", "Entity Simulation")
            add("jei.lazy.simulation.output_range", "Chance: %s%% · rolls: %s–%s")
            add("jei.lazy.simulation.loot_table_output", "Loot table output; amount and chance vary")
            add("jei.lazy.simulation.block_loot_output", "Outer chance: %s%% · table rolls: %s–%s; inner results use the loaded loot table")
            add("jei.lazy.simulation.group", "Simulation group: %s")
            add("command.lazy.simulation.inspect.header", "Simulation target: %s · context: %s")
            add("command.lazy.simulation.inspect.candidate", "[%s] %s · group %s · priority %s · %s condition(s) · %s")
            add("command.lazy.simulation.inspect.matches", "matches")
            add("command.lazy.simulation.inspect.missing_tools", "missing conditions")
            add("command.lazy.simulation.inspect.selected", "Selected simulation: %s (group %s)")
            add("command.lazy.simulation.inspect.conflict", "Conflicting simulations: %s")
            add("command.lazy.simulation.inspect.unavailable", "No simulation is available in this context")
            add("command.lazy.simulation.inspect.not_chamber", "No loaded Simulation Chamber at %s %s %s")
            add("config.jade.plugin_lazy.simulation_chamber", "Simulation Chamber status")
            add("config.jade.plugin_lazy.simulation_chamber_item_storage", "Simulation Chamber items")
            add("jade.lazy.simulation_chamber.progress", "Progress: %s%%")
            add("jade.lazy.simulation_chamber.multipliers", "Speed ×%s · output ×%s")
            add("jade.lazy.simulation_chamber.pending", "Paused: waiting to commit")
            add("lazy.simulation", "Simulation Chamber")
            add("lazy.simulation.desc", "Server-authoritative simulation chamber settings")
            add("lazy.simulation.defaultDuration", "Default cycle duration")
            add("lazy.simulation.rollBudgetPerTick", "Simulation roll budget per tick")
            add("lazy.simulation.taggedMaterials", "Tagged material recipes")
            add("lazy.simulation.taggedMaterialDuration", "Tagged material duration")
            add("lazy.simulation.t1SpeedMultiplier", "T1 speed multiplier")
            add("lazy.simulation.t1OutputMultiplier", "T1 output multiplier")
            add("lazy.simulation.t2SpeedMultiplier", "T2 speed multiplier")
            add("lazy.simulation.t2OutputMultiplier", "T2 output multiplier")
            add("lazy.simulation.t3SpeedMultiplier", "T3 speed multiplier")
            add("lazy.simulation.t3OutputMultiplier", "T3 output multiplier")
            add("lazy.simulation.t4SpeedMultiplier", "T4 speed multiplier")
            add("lazy.simulation.t4OutputMultiplier", "T4 output multiplier")
            add("lazy.simulation.t5SpeedMultiplier", "T5 speed multiplier")
            add("lazy.simulation.t5OutputMultiplier", "T5 output multiplier")
            addItem({ DataGenExports.teleporterItem() }, "Teleporter")
            addBlock({ DataGenExports.encapsulatedSpaceWallBlock() }, "Encapsulated Space Wall")
            addBlock({ DataGenExports.encapsulatedSpaceFrameBlock() }, "Encapsulated Space Frame")
            addItem({ DataGenExports.energyBatteryItem() }, "Energy Battery")
            addItem({ DataGenExports.eternalBatteryItem() }, "Eternal Battery")
            add("biome.lazy.void", "Void")
            add("dimension.minecraft.overworld", "Overworld")
            add("dimension.minecraft.the_end", "The End")
            add("dimension.minecraft.the_nether", "The Nether")
            add("dimension.lazy.void", "Void")
            add("tab.lazy", "Lazy")
            add("message.lazy.buffer.status", "Buffer: %s / %s items, %s / %s mB")
            add("gui.lazy.buffer.summary", "Items %s / %s  ·  Fluids %s / %s mB")
            add("gui.lazy.buffer.items", "Items")
            add("gui.lazy.buffer.fluids", "Fluids")
            add("gui.lazy.buffer.item_count", "×%s")
            add("gui.lazy.buffer.empty", "Empty")
            add("gui.lazy.buffer.clear", "Clear contents")
            add("gui.lazy.buffer.confirm.title", "Clear buffer?")
            add("gui.lazy.buffer.confirm.description", "All stored items and fluids will be destroyed.")
            add("gui.lazy.buffer.confirm", "Clear")
            add("gui.lazy.buffer.cancel", "Cancel")
            add("gui.lazy.buffer.unavailable", "Buffer is no longer available")
            add("gui.lazy.energy_source.output_rate", "Output: %s FE/t")
            add("gui.lazy.io.open", "Open IO settings")
            add("gui.lazy.io.title", "IO settings")
            add("gui.lazy.io.mode.passive", "Passive")
            add("gui.lazy.io.mode.face", "Faces")
            add("gui.lazy.io.mode.network", "Network")
            add("gui.lazy.io.auto_eject", "Auto-eject")
            add("gui.lazy.io.auto_eject.tooltip", "Push outputs into faces configured for output")
            add("gui.lazy.io.enabled", "Enabled")
            add("gui.lazy.io.disabled", "Disabled")
            add("gui.lazy.io.network.empty", "No network output providers are available")
            add("gui.lazy.io.side_mode.none", "Disabled")
            add("gui.lazy.io.side_mode.input", "Input")
            add("gui.lazy.io.side_mode.output", "Output")
            add("gui.lazy.io.side_mode.both", "Input and output")
            addIoSideTranslations(::add, "Top", "T", "Left", "L", "Front", "F", "Right", "R", "Bottom", "D", "Back", "B")
            add("tooltip.lazy.configuration_card.mode", "Mode: %s")
            add("tooltip.lazy.configuration_card.eject", "Auto-eject: %s")
            add("tooltip.lazy.configuration_card.network", "Network: %s")
            add("tooltip.lazy.configuration_card.usage", "Use on a machine to apply; sneak-use to copy its settings")
            add("message.lazy.configuration_card.ambiguous", "Multiple configuration cards disagree; no IO template was applied")
            add("message.lazy.configuration_card.applied", "Applied IO configuration: %s")
            add("message.lazy.configuration_card.copied", "Copied the machine's IO configuration")
            add("message.lazy.configuration_card.incompatible", "This machine cannot use the card's network target")
            add("message.lazy.modular_configurator.cleared", "Cleared all integration configurations")
            add("message.lazy.modular_configurator.nothing_to_clear", "There are no integration configurations to clear")
            add("gui.lazy.io.capability.mekanism_chemical", "Chemicals")
            add("message.lazy.modular_configurator.mekanism.security_failed", "Mekanism access denied; nothing was changed")
            add(
                "message.lazy.modular_configurator.mekanism.nothing_to_paste",
                "No copied Mekanism configuration is available to paste",
            )
            add("message.lazy.modular_configurator.mekanism.invalid_data", "The saved Mekanism configuration is invalid")
            add(
                "message.lazy.modular_configurator.mekanism.machine_mismatch",
                "Configuration is for %s, not %s",
            )
            add(
                "message.lazy.modular_configurator.mekanism.copied_no_upgrades",
                "Copied %s configuration; no upgrades are installed",
            )
            add("message.lazy.modular_configurator.mekanism.copied", "Copied %s configuration and upgrades: %s")
            add("message.lazy.modular_configurator.mekanism.copy_failed", "Failed to copy the Mekanism configuration")
            add(
                "message.lazy.modular_configurator.mekanism.apply_failed",
                "Failed to apply the Mekanism configuration; no upgrades were used",
            )
            add("message.lazy.modular_configurator.mekanism.applied_no_upgrades", "Configuration applied; no upgrades were recorded")
            add(
                "message.lazy.modular_configurator.mekanism.applied_satisfied",
                "Configuration applied; installed upgrades already satisfy the template",
            )
            add("message.lazy.modular_configurator.mekanism.applied_complete", "Configuration applied; installed upgrades: %s")
            add(
                "message.lazy.modular_configurator.mekanism.applied_partial",
                "Configuration applied; installed %s; missing %s",
            )
            add("message.lazy.modular_configurator.mekanism.applied_none", "Configuration applied; no upgrades installed; missing %s")
            add("message.lazy.modular_configurator.mekanism.upgrade_entry", "%s ×%s")
            add("message.lazy.modular_configurator.mekanism.unknown_machine", "Unknown machine")
            add("guide.lazy.name", "Lazy Guide")
            add("gui.lazy.io.network_paused", "Network output paused; select a target again")
            add("gui.lazy.io.network.unbound", "No network target")
            add("gui.lazy.io.network.bound", "Connected: %s")
            add("gui.lazy.io.network.unknown_provider", "Unknown provider (%s)")
            add("gui.lazy.io.network.unknown", "Unknown network")
            add("gui.lazy.io.network.resume", "Resume")
            add("gui.lazy.io.network.resume.tooltip", "Resume output after an unconfirmed transfer")
            add("gui.lazy.io.network.disconnect", "Disconnect")
            add("gui.lazy.io.network.disconnect.tooltip", "Clear the network target and return to passive")
            add("gui.lazy.io.passive_hint", "Automatic output is disabled")
            add("gui.lazy.io.provider.beyonddimensions", "Beyond Dimensions main network")
            add("gui.lazy.io.provider.capabilities", "Accepts: %s")
            add("gui.lazy.io.provider.incompatible", "Waiting: this machine's output is not currently supported")
            add("gui.lazy.io.capability.item", "Items")
            add("gui.lazy.io.capability.fluid", "Fluids")
            add("gui.lazy.io.capability.energy", "FE")
            add("message.lazy.io.network.unavailable", "Network integration is unavailable")
            add("message.lazy.io.network.success", "Network output target set: %s")
            add("message.lazy.io.network.no_target", "No primary network target is selected")
            add("message.lazy.io.network.unlinked", "The Configuration Card is not linked")
            add("message.lazy.io.network.ambiguous", "Multiple network targets found; hold the intended Configuration Card")
            add("message.lazy.io.network.incompatible", "This machine and network have no compatible output capability")
            add("message.lazy.io.network.failed", "Failed to resolve the network target")
            add("message.lazy.beyond_dimensions.no_primary_network", "No primary dimension network is selected")
            add("message.lazy.beyond_dimensions.unavailable", "Beyond Dimensions integration is unavailable")
            add("gui.lazy.repairer.repair", "Repair item")
            add("tooltip.lazy.buffer.contents", "%s / %s items, %s / %s mB")
            add("gui.lazy.replicator.resource.empty", "Left-click to mark an item; right-click with a resource container")
            add("gui.lazy.replicator.resource.selected", "%s × %s per operation")
            add("gui.lazy.replicator.amount.edit", "Edit amount (also middle-click the resource)")
            add("gui.lazy.replicator.amount.title", "Amount per operation")
            add("gui.lazy.replicator.amount.decrease", "Decrease by one resource unit")
            add("gui.lazy.replicator.amount.increase", "Increase by one resource unit")
            add("gui.lazy.replicator.interval", "%s ticks")
            add("tooltip.lazy.replicator.resource", "Resource: %s × %s")
            add("tooltip.lazy.replicator.interval", "Push interval: %s ticks")
            add("config.jade.plugin_lazy.buffer", "Buffer status")
            add("config.jade.plugin_lazy.energy_source", "Energy Source status")
            add("config.jade.plugin_lazy.replicator", "Replicator status")
            add("config.jade.plugin_lazy.repairer", "Repairer status")
            add("config.jade.plugin_lazy.shaper_item_storage", "Shaper items")
            add("jade.lazy.output", "Output: %s")
            add("jade.lazy.output.passive", "Passive")
            add("jade.lazy.output.face", "Face output • eject %s")
            add("jade.lazy.output.network", "Network")
            add("jade.lazy.on", "On")
            add("jade.lazy.off", "Off")
            add(
                "jade.lazy.buffer.contents",
                "Items: %s/%s • Fluid: %s/%s mB",
            )
            add("jade.lazy.replicator.unmarked_output", "No output marked")
            add("jade.lazy.replicator.resource", "%s × %s per operation")
            add("jade.lazy.replicator.generation_interval", "Generation interval: %s ticks")
            add("jade.lazy.repairer.item", "Item: %s")
            add("jade.lazy.repairer.durability", "Durability: %s / %s")
            add("message.lazy.energy_battery.transfer", "Energy transferred: %s FE")
            add("message.lazy.rise.not_found", "No open-sky block found above")
            add("message.lazy.rise.player_only", "This command can only be used by players")
            add("message.lazy.rise.success", "Teleported to the surface")
            add("message.lazy.rise.unavailable_in_void", "Rise cannot be used in the Void")
            add("message.lazy.debug.repair_space.player_only", "This command can only be used by players")
            add("message.lazy.debug.repair_space.not_in_void", "You must be in the Void dimension")
            add("message.lazy.debug.repair_space.dimension_missing", "The Void dimension is unavailable")
            add("message.lazy.debug.repair_space.not_in_space", "You are not inside an active encapsulated space")
            add("message.lazy.debug.repair_space.failed", "Could not repair the encapsulated-space walls")
            add(
                "message.lazy.debug.repair_space.result",
                "Space %s bounds: (%s, %s, %s)–(%s, %s, %s); checked %s shell positions and repaired %s",
            )
            add("message.lazy.protection.damage_cap.status", "Damage cap: %s (threshold: %s)")
            add("message.lazy.protection.damage_cap.enabled", "Enabled")
            add("message.lazy.protection.damage_cap.disabled", "Disabled")
            add("message.lazy.protection.damage_cap.on", "Damage cap enabled")
            add("message.lazy.protection.damage_cap.off", "Damage cap disabled")
            add("message.lazy.protection.damage_cap.set", "Damage cap threshold set to %s")
            add("message.lazy.protection.damage_cap.reset", "Damage cap settings cleared")
            add("message.lazy.protection.damage_cap.player_only", "This command can only be used by players")
            add("message.lazy.teleporter.cooldown", "Teleporter is cooling down")
            add("message.lazy.teleporter.dimension_blacklisted", "The teleporter cannot be used in this dimension")
            add("message.lazy.teleporter.dimension_missing", "Teleport failed: target dimension is unavailable")
            add("message.lazy.teleporter.no_safe_destination", "Teleport failed: no safe destination found")
            add("message.lazy.teleporter.no_safe_return", "Teleport failed: the current return point is unsafe")
            add("message.lazy.teleporter.transition_failed", "Teleport failed during dimension transfer")
            add("message.lazy.teleporter.success", "Teleported successfully; cooldown: %s seconds")
            add("message.lazy.teleporter.activation_rejected", "The Teleporter is not available")
            add("message.lazy.teleporter.space_not_owner", "You cannot manage this encapsulated space")
            add("message.lazy.teleporter.space_not_found", "That encapsulated space no longer exists")
            add("message.lazy.teleporter.space_limit", "You have reached the encapsulated-space limit")
            add("message.lazy.teleporter.space_create_failed", "Could not create the encapsulated space")
            add("message.lazy.teleporter.space_delete_failed", "Could not delete the encapsulated space")
            add("message.lazy.teleporter.no_space_allocation", "No valid encapsulated-space location is available")
            add("message.lazy.teleporter.hub_unsafe", "The 0,0 platform is not safe")
            add("message.lazy.teleporter.not_in_void", "You are not in the Void")
            add("message.lazy.teleporter.space_invalid_name", "Names must contain 1–32 characters and no control characters")
            add("space.lazy.default_name", "Encapsulated Box %s")
            add("gui.lazy.teleporter.create", "Create")
            add("gui.lazy.teleporter.create_title", "Create encapsulated space")
            add("gui.lazy.teleporter.create_prompt", "Create a new encapsulated space?")
            add("gui.lazy.teleporter.confirm_create", "Create")
            add("gui.lazy.teleporter.rename", "Rename")
            add("gui.lazy.teleporter.move_up", "Move up")
            add("gui.lazy.teleporter.move_down", "Move down")
            add("gui.lazy.teleporter.rename_title", "Rename encapsulated space")
            add("gui.lazy.teleporter.rename_prompt", "Enter a new name for the selected space.")
            add("gui.lazy.teleporter.confirm_rename", "Rename")
            add("gui.lazy.teleporter.travel", "Travel to space")
            add("gui.lazy.teleporter.hub", "Travel to origin")
            add("gui.lazy.teleporter.return", "Return outside")
            add("gui.lazy.teleporter.delete", "Delete")
            add("gui.lazy.teleporter.delete_title", "Delete encapsulated space")
            add("gui.lazy.teleporter.confirm_delete", "Delete permanently")
            add("gui.lazy.teleporter.delete_prompt", "Delete %s (%s)? Its entire contents will be destroyed.")
            add("gui.lazy.teleporter.search", "Filter spaces...")
            add("gui.lazy.teleporter.previous_page", "Previous page")
            add("gui.lazy.teleporter.next_page", "Next page")
            add("gui.lazy.teleporter.no_selection", "No encapsulated space selected")
            add("gui.lazy.teleporter.uuid", "ID: %s")
            add("gui.lazy.teleporter.owner", "Owner: %s")
            add("screen.lazy.teleporter.returning", "Returning to %s...")
            add("screen.lazy.teleporter.traveling_to_void", "Traveling to the Void...")
            add("curios.identifier.teleporter", "Teleporter")
            add("curios.identifier.configuration_card", "Configuration Card")
            add("key.categories.lazy", "Lazy")
            add("key.lazy.teleporter.activate", "Activate Teleporter")
            add("lazy.teleporter", "Teleporter")
            add("lazy.teleporter.desc", "Server-authoritative teleporter settings")
            add("lazy.teleporter.cooldownSeconds", "Cooldown")
            add("lazy.teleporter.cooldownSeconds.desc", "Cooldown in seconds after a successful teleport.")
            add("lazy.teleporter.safeSearchRadius", "Safe search radius")
            add("lazy.teleporter.safeSearchRadius.desc", "Horizontal radius searched for a safe destination.")
            add("lazy.teleporter.maxSpacesPerPlayer", "Maximum spaces per player")
            add(
                "lazy.teleporter.maxSpacesPerPlayer.desc",
                "Maximum number of active encapsulated spaces per player; operators bypass this limit.",
            )
            add("lazy.repairer", "Repairer")
            add("lazy.repairer.desc", "Server-authoritative repairer settings")
            add("lazy.repairer.minimumRepairPercent", "Minimum repair percentage")
            add(
                "lazy.repairer.minimumRepairPercent.desc",
                "Minimum percentage of an item's maximum durability repaired per button press.",
            )
            add("lazy.repairer.maximumRepairPercent", "Maximum repair percentage")
            add(
                "lazy.repairer.maximumRepairPercent.desc",
                "Maximum percentage of an item's maximum durability repaired per button press.",
            )
            LanguageContributions.english().forEach(::add)
        }
    }

    private class ChineseLanguage(
        output: PackOutput,
    ) : LanguageProvider(output, MOD_ID, "zh_cn") {
        override fun addTranslations() {
            addBlock({ DataGenExports.machineCasingBlock() }, "机器外壳")
            addItem({ DataGenExports.configurationCardItem() }, "配置卡")
            addItem({ DataGenExports.modularConfiguratorItem() }, "模块化配置器")
            addBlock({ DataGenExports.bufferBlock() }, "缓冲器")
            addBlock({ DataGenExports.energySourceBlock() }, "能量源")
            addBlock({ DataGenExports.replicatorBlock() }, "复制器")
            addBlock({ DataGenExports.repairerBlock() }, "修复器")
            addBlock({ DataGenExports.shaperBlock() }, "塑形机")
            addItem({ DataGenExports.teleporterItem() }, "传送器")
            addBlock({ DataGenExports.encapsulatedSpaceWallBlock() }, "封装空间墙")
            addBlock({ DataGenExports.encapsulatedSpaceFrameBlock() }, "封装空间边框")
            addItem({ DataGenExports.energyBatteryItem() }, "能量电池")
            addItem({ DataGenExports.eternalBatteryItem() }, "永恒电池")
            addBlock({ DataGenExports.simulationBlock() }, "模拟室")
            addItem({ DataGenExports.dataModelItem() }, "数据模型")
            addItem({ DataGenExports.processingCoreT1() }, "处理核心 T1")
            addItem({ DataGenExports.processingCoreT2() }, "处理核心 T2")
            addItem({ DataGenExports.processingCoreT3() }, "处理核心 T3")
            addItem({ DataGenExports.processingCoreT4() }, "处理核心 T4")
            addItem({ DataGenExports.processingCoreT5() }, "处理核心 T5")
            add("tooltip.lazy.shaper.contents", "包含已保存的塑形材料")
            add("gui.lazy.shaper.sample", "样品")
            add("gui.lazy.shaper.input", "输入")
            add("gui.lazy.shaper.output", "输出")
            add("gui.lazy.shaper.sample.empty", "向机器展示想要制作的形态")
            add("gui.lazy.shaper.sample.unknown", "所选样品已不再属于已知材料形态")
            add("gui.lazy.shaper.sample.selected", "目标：%s")
            add("gui.lazy.shaper.sample.unavailable", "当前材料没有可用的 %s")
            add("gui.lazy.shaper.conversion", "%s × %s → %s × %s")
            add("jei.lazy.shaping", "材料塑形")
            add("jei.lazy.shaping.sample", "将这种形态放入样品槽")
            add("lazy.material", "材料形态")
            add("lazy.material.desc", "共用的材料形态产物选择设置")
            add("lazy.material.modPriority", "材料模组优先级")
            add("material_form.lazy.nugget", "粒")
            add("material_form.lazy.ingot", "锭")
            add("material_form.lazy.gem", "宝石")
            add("material_form.lazy.dust", "粉")
            add("material_form.lazy.raw_material", "粗矿")
            add("material_form.lazy.plate", "板")
            add("material_form.lazy.rod", "杆")
            add("material_form.lazy.wire", "线")
            add("material_form.lazy.gear", "齿轮")
            add("material_form.lazy.storage_block", "块")
            add("material_form.lazy.raw_storage_block", "粗矿块")
            add("tooltip.lazy.data_model.blank", "未绑定——对生物使用以绑定")
            add("tooltip.lazy.data_model.bound", "已绑定：%s——潜行使用以清除")
            add("tooltip.lazy.simulation_chamber.contents", "包含已保存的模拟内容")
            add("gui.lazy.simulation_chamber.pending", "正在等待提交已生成的随机结果")
            add("gui.lazy.machine.output_types_full", "输出资源种类仓已满")
            add("gui.lazy.machine.network_unknown", "网络结果未知——输出已暂停")
            add("gui.lazy.simulation_chamber.output_multiplier", "产出倍率：×%s")
            add("gui.lazy.simulation_chamber.speed_multiplier", "速度倍率：×%s")
            add("jei.lazy.item_simulation", "物品模拟")
            add("jei.lazy.entity_simulation", "实体模拟")
            add("jei.lazy.simulation.output_range", "概率：%s%% · 抽取次数：%s–%s")
            add("jei.lazy.simulation.loot_table_output", "战利品表产物；数量与概率动态决定")
            add("jei.lazy.simulation.block_loot_output", "外层概率：%s%% · 战利品表抽取：%s–%s 次；内部结果由已加载战利品表决定")
            add("jei.lazy.simulation.group", "模拟分组：%s")
            add("command.lazy.simulation.inspect.header", "模拟目标：%s · 上下文：%s")
            add("command.lazy.simulation.inspect.candidate", "[%s] %s · 分组 %s · 优先级 %s · %s 项条件 · %s")
            add("command.lazy.simulation.inspect.matches", "匹配")
            add("command.lazy.simulation.inspect.missing_tools", "缺少条件")
            add("command.lazy.simulation.inspect.selected", "最终选择：%s（分组 %s）")
            add("command.lazy.simulation.inspect.conflict", "模拟配方冲突：%s")
            add("command.lazy.simulation.inspect.unavailable", "当前上下文没有可用模拟")
            add("command.lazy.simulation.inspect.not_chamber", "%s %s %s 处没有已加载的模拟室")
            add("config.jade.plugin_lazy.simulation_chamber", "模拟室状态")
            add("config.jade.plugin_lazy.simulation_chamber_item_storage", "模拟室物品")
            add("jade.lazy.simulation_chamber.progress", "进度：%s%%")
            add("jade.lazy.simulation_chamber.multipliers", "速度 ×%s · 产出 ×%s")
            add("jade.lazy.simulation_chamber.pending", "已暂停：等待提交")
            add("lazy.simulation", "模拟室")
            add("lazy.simulation.desc", "由服务端控制的模拟室设置")
            add("lazy.simulation.defaultDuration", "默认周期时长")
            add("lazy.simulation.rollBudgetPerTick", "每刻模拟抽取预算")
            add("lazy.simulation.taggedMaterials", "标签材料配方")
            add("lazy.simulation.taggedMaterialDuration", "标签材料周期时长")
            add("lazy.simulation.t1SpeedMultiplier", "T1 速度倍率")
            add("lazy.simulation.t1OutputMultiplier", "T1 产出倍率")
            add("lazy.simulation.t2SpeedMultiplier", "T2 速度倍率")
            add("lazy.simulation.t2OutputMultiplier", "T2 产出倍率")
            add("lazy.simulation.t3SpeedMultiplier", "T3 速度倍率")
            add("lazy.simulation.t3OutputMultiplier", "T3 产出倍率")
            add("lazy.simulation.t4SpeedMultiplier", "T4 速度倍率")
            add("lazy.simulation.t4OutputMultiplier", "T4 产出倍率")
            add("lazy.simulation.t5SpeedMultiplier", "T5 速度倍率")
            add("lazy.simulation.t5OutputMultiplier", "T5 产出倍率")
            add("biome.lazy.void", "虚空")
            add("dimension.minecraft.overworld", "主世界")
            add("dimension.minecraft.the_end", "末地")
            add("dimension.minecraft.the_nether", "下界")
            add("dimension.lazy.void", "虚空")
            add("tab.lazy", "Lazy")
            add("message.lazy.buffer.status", "缓冲器：物品 %s / %s，流体 %s / %s mB")
            add("gui.lazy.buffer.summary", "物品 %s / %s  ·  流体 %s / %s mB")
            add("gui.lazy.buffer.items", "物品")
            add("gui.lazy.buffer.fluids", "流体")
            add("gui.lazy.buffer.item_count", "×%s")
            add("gui.lazy.buffer.empty", "空")
            add("gui.lazy.buffer.clear", "清空内容")
            add("gui.lazy.buffer.confirm.title", "清空缓冲器？")
            add("gui.lazy.buffer.confirm.description", "其中的全部物品和流体都会被销毁。")
            add("gui.lazy.buffer.confirm", "确认清空")
            add("gui.lazy.buffer.cancel", "取消")
            add("gui.lazy.buffer.unavailable", "缓冲器已不可用")
            add("gui.lazy.energy_source.output_rate", "输出：%s FE/t")
            add("gui.lazy.io.open", "打开 IO 设置")
            add("gui.lazy.io.title", "IO设置")
            add("gui.lazy.io.mode.passive", "被动")
            add("gui.lazy.io.mode.face", "面配置")
            add("gui.lazy.io.mode.network", "网络")
            add("gui.lazy.io.auto_eject", "自动弹出")
            add("gui.lazy.io.auto_eject.tooltip", "向配置为输出的面主动推送产物")
            add("gui.lazy.io.enabled", "启用")
            add("gui.lazy.io.disabled", "禁用")
            add("gui.lazy.io.network.empty", "没有可用的网络输出提供者")
            add("gui.lazy.io.side_mode.none", "禁用")
            add("gui.lazy.io.side_mode.input", "输入")
            add("gui.lazy.io.side_mode.output", "输出")
            add("gui.lazy.io.side_mode.both", "输入和输出")
            addIoSideTranslations(::add, "顶部", "上", "左侧", "左", "正面", "前", "右侧", "右", "底部", "下", "背面", "后")
            add("tooltip.lazy.configuration_card.mode", "模式：%s")
            add("tooltip.lazy.configuration_card.eject", "自动弹出：%s")
            add("tooltip.lazy.configuration_card.network", "网络：%s")
            add("tooltip.lazy.configuration_card.usage", "对机器使用以应用配置；潜行使用则复制机器的配置")
            add("message.lazy.configuration_card.ambiguous", "多张配置卡的设置不一致，未应用 IO 模板")
            add("message.lazy.configuration_card.applied", "已应用 IO 配置：%s")
            add("message.lazy.configuration_card.copied", "已复制该机器的 IO 配置")
            add("message.lazy.configuration_card.incompatible", "该机器无法使用配置卡上的网络目标")
            add("message.lazy.modular_configurator.cleared", "已清除全部联动配置")
            add("message.lazy.modular_configurator.nothing_to_clear", "没有可清除的联动配置")
            add("gui.lazy.io.capability.mekanism_chemical", "化学品")
            add("message.lazy.modular_configurator.mekanism.security_failed", "没有 Mekanism 访问权限，未进行任何修改")
            add("message.lazy.modular_configurator.mekanism.nothing_to_paste", "尚未复制 Mekanism 配置，无法粘贴")
            add("message.lazy.modular_configurator.mekanism.invalid_data", "保存的 Mekanism 配置无效")
            add("message.lazy.modular_configurator.mekanism.machine_mismatch", "保存的是 %s 配置，不能用于 %s")
            add("message.lazy.modular_configurator.mekanism.copied_no_upgrades", "已复制 %s 配置；该机器未安装升级")
            add("message.lazy.modular_configurator.mekanism.copied", "已复制 %s 配置与升级：%s")
            add("message.lazy.modular_configurator.mekanism.copy_failed", "复制 Mekanism 配置失败")
            add("message.lazy.modular_configurator.mekanism.apply_failed", "应用 Mekanism 配置失败；未消耗升级")
            add("message.lazy.modular_configurator.mekanism.applied_no_upgrades", "配置已应用；没有记录升级")
            add("message.lazy.modular_configurator.mekanism.applied_satisfied", "配置已应用；目标机器的升级已经满足模板")
            add("message.lazy.modular_configurator.mekanism.applied_complete", "配置已应用；已安装升级：%s")
            add("message.lazy.modular_configurator.mekanism.applied_partial", "配置已应用；已安装 %s；缺少 %s")
            add("message.lazy.modular_configurator.mekanism.applied_none", "配置已应用；未安装升级；缺少 %s")
            add("message.lazy.modular_configurator.mekanism.upgrade_entry", "%s ×%s")
            add("message.lazy.modular_configurator.mekanism.unknown_machine", "未知机器")
            add("guide.lazy.name", "Lazy 指南")
            add("gui.lazy.io.network_paused", "网络输出已暂停；请重新选择目标")
            add("gui.lazy.io.network.unbound", "尚未绑定网络")
            add("gui.lazy.io.network.bound", "已连接：%s")
            add("gui.lazy.io.network.unknown_provider", "未知提供者（%s）")
            add("gui.lazy.io.network.unknown", "未知网络")
            add("gui.lazy.io.network.resume", "恢复输出")
            add("gui.lazy.io.network.resume.tooltip", "在无法确认的传输之后恢复输出")
            add("gui.lazy.io.network.disconnect", "断开连接")
            add("gui.lazy.io.network.disconnect.tooltip", "清除网络目标并回到被动模式")
            add("gui.lazy.io.passive_hint", "已关闭自动输出")
            add("gui.lazy.io.provider.beyonddimensions", "超越维度主网络")
            add("gui.lazy.io.provider.capabilities", "可接收：%s")
            add("gui.lazy.io.provider.incompatible", "等待中：当前不支持该机器的输出能力")
            add("gui.lazy.io.capability.item", "物品")
            add("gui.lazy.io.capability.fluid", "流体")
            add("gui.lazy.io.capability.energy", "FE")
            add("message.lazy.io.network.unavailable", "网络集成当前不可用")
            add("message.lazy.io.network.success", "网络输出目标已设置：%s")
            add("message.lazy.io.network.no_target", "尚未选择主网络目标")
            add("message.lazy.io.network.unlinked", "配置卡尚未链接")
            add("message.lazy.io.network.ambiguous", "发现多个网络目标；请手持所需的配置卡")
            add("message.lazy.io.network.incompatible", "该机器与网络没有兼容的输出能力")
            add("message.lazy.io.network.failed", "解析网络目标失败")
            add("message.lazy.beyond_dimensions.no_primary_network", "尚未选择主维度网络")
            add("message.lazy.beyond_dimensions.unavailable", "超越维度兼容当前不可用")
            add("gui.lazy.repairer.repair", "修复物品")
            add("tooltip.lazy.buffer.contents", "物品 %s / %s，流体 %s / %s mB")
            add("gui.lazy.replicator.resource.empty", "左键标记物品；手持资源容器时右键标记内容")
            add("gui.lazy.replicator.resource.selected", "每次生成 %s × %s")
            add("gui.lazy.replicator.amount.edit", "编辑数量（也可中键资源）")
            add("gui.lazy.replicator.amount.title", "每次生成数量")
            add("gui.lazy.replicator.amount.decrease", "减少一个资源单位")
            add("gui.lazy.replicator.amount.increase", "增加一个资源单位")
            add("gui.lazy.replicator.interval", "%s 刻")
            add("tooltip.lazy.replicator.resource", "资源：%s × %s")
            add("tooltip.lazy.replicator.interval", "推送间隔：%s 刻")
            add("config.jade.plugin_lazy.buffer", "缓冲器状态")
            add("config.jade.plugin_lazy.energy_source", "能量源状态")
            add("config.jade.plugin_lazy.replicator", "复制器状态")
            add("config.jade.plugin_lazy.repairer", "修复器状态")
            add("config.jade.plugin_lazy.shaper_item_storage", "塑形机物品")
            add("jade.lazy.output", "输出：%s")
            add("jade.lazy.output.passive", "被动")
            add("jade.lazy.output.face", "面输出 • 弹出 %s")
            add("jade.lazy.output.network", "网络")
            add("jade.lazy.on", "开")
            add("jade.lazy.off", "关")
            add(
                "jade.lazy.buffer.contents",
                "物品：%s/%s • 流体：%s/%s mB",
            )
            add("jade.lazy.replicator.unmarked_output", "未标记输出")
            add("jade.lazy.replicator.resource", "每次生成 %s × %s")
            add("jade.lazy.replicator.generation_interval", "生成间隔：%s 刻")
            add("jade.lazy.repairer.item", "物品：%s")
            add("jade.lazy.repairer.durability", "耐久：%s / %s")
            add("message.lazy.energy_battery.transfer", "已传输能量：%s FE")
            add("message.lazy.rise.not_found", "未找到上方可见天空的位置")
            add("message.lazy.rise.player_only", "该命令只能由玩家执行")
            add("message.lazy.rise.success", "已传送到地表")
            add("message.lazy.rise.unavailable_in_void", "无法在虚空维度使用 rise")
            add("message.lazy.debug.repair_space.player_only", "该命令只能由玩家执行")
            add("message.lazy.debug.repair_space.not_in_void", "你必须处于虚空维度")
            add("message.lazy.debug.repair_space.dimension_missing", "虚空维度不可用")
            add("message.lazy.debug.repair_space.not_in_space", "你当前不在活动的封装空间内")
            add("message.lazy.debug.repair_space.failed", "无法修补封装空间墙壁")
            add(
                "message.lazy.debug.repair_space.result",
                "空间 %s 外壳范围：(%s, %s, %s)–(%s, %s, %s)；检查 %s 个墙壁坐标，修复 %s 个",
            )
            add("message.lazy.protection.damage_cap.status", "伤害上限：%s（阈值：%s）")
            add("message.lazy.protection.damage_cap.enabled", "已开启")
            add("message.lazy.protection.damage_cap.disabled", "已关闭")
            add("message.lazy.protection.damage_cap.on", "伤害上限已开启")
            add("message.lazy.protection.damage_cap.off", "伤害上限已关闭")
            add("message.lazy.protection.damage_cap.set", "伤害上限阈值已设为 %s")
            add("message.lazy.protection.damage_cap.reset", "伤害上限设置已清除")
            add("message.lazy.protection.damage_cap.player_only", "该命令只能由玩家执行")
            add("message.lazy.teleporter.cooldown", "传送器冷却中")
            add("message.lazy.teleporter.dimension_blacklisted", "当前维度禁止使用传送器")
            add("message.lazy.teleporter.dimension_missing", "传送失败：目标维度不可用")
            add("message.lazy.teleporter.no_safe_destination", "传送失败：未找到安全落点")
            add("message.lazy.teleporter.no_safe_return", "传送失败：当前位置不能作为安全返回点")
            add("message.lazy.teleporter.transition_failed", "跨维度传送失败")
            add("message.lazy.teleporter.success", "传送成功；冷却 %s 秒")
            add("message.lazy.teleporter.activation_rejected", "当前无法使用传送器")
            add("message.lazy.teleporter.space_not_owner", "你无权管理这个封装空间")
            add("message.lazy.teleporter.space_not_found", "该封装空间已不存在")
            add("message.lazy.teleporter.space_limit", "你的封装空间数量已达上限")
            add("message.lazy.teleporter.space_create_failed", "无法创建封装空间")
            add("message.lazy.teleporter.space_delete_failed", "无法删除封装空间")
            add("message.lazy.teleporter.no_space_allocation", "没有可用的封装空间位置")
            add("message.lazy.teleporter.hub_unsafe", "0,0 平台当前不安全")
            add("message.lazy.teleporter.not_in_void", "你当前不在虚空维度")
            add("message.lazy.teleporter.space_invalid_name", "名称须为 1–32 个字符，且不能包含控制字符")
            add("space.lazy.default_name", "封装箱 %s")
            add("gui.lazy.teleporter.create", "创建")
            add("gui.lazy.teleporter.create_title", "创建封装空间")
            add("gui.lazy.teleporter.create_prompt", "要创建一个新的封装空间吗？")
            add("gui.lazy.teleporter.confirm_create", "创建")
            add("gui.lazy.teleporter.rename", "重命名")
            add("gui.lazy.teleporter.move_up", "上移")
            add("gui.lazy.teleporter.move_down", "下移")
            add("gui.lazy.teleporter.rename_title", "重命名封装空间")
            add("gui.lazy.teleporter.rename_prompt", "输入所选封装空间的新名称。")
            add("gui.lazy.teleporter.confirm_rename", "重命名")
            add("gui.lazy.teleporter.travel", "前往空间")
            add("gui.lazy.teleporter.hub", "前往原点")
            add("gui.lazy.teleporter.return", "返回外界")
            add("gui.lazy.teleporter.delete", "删除")
            add("gui.lazy.teleporter.delete_title", "删除封装空间")
            add("gui.lazy.teleporter.confirm_delete", "永久删除")
            add("gui.lazy.teleporter.delete_prompt", "删除 %s（%s）？其中全部内容都会被摧毁。")
            add("gui.lazy.teleporter.search", "筛选封装空间……")
            add("gui.lazy.teleporter.previous_page", "上一页")
            add("gui.lazy.teleporter.next_page", "下一页")
            add("gui.lazy.teleporter.no_selection", "未选择封装空间")
            add("gui.lazy.teleporter.uuid", "ID：%s")
            add("gui.lazy.teleporter.owner", "所有者：%s")
            add("screen.lazy.teleporter.returning", "正在返回%s……")
            add("screen.lazy.teleporter.traveling_to_void", "正在前往虚空……")
            add("curios.identifier.teleporter", "传送器")
            add("curios.identifier.configuration_card", "配置卡")
            add("key.categories.lazy", "懒狗工具箱")
            add("key.lazy.teleporter.activate", "激活传送器")
            add("lazy.teleporter", "传送器")
            add("lazy.teleporter.desc", "由服务器控制的传送器设置")
            add("lazy.teleporter.cooldownSeconds", "冷却时间")
            add("lazy.teleporter.cooldownSeconds.desc", "成功传送后的冷却秒数。")
            add("lazy.teleporter.safeSearchRadius", "安全搜索半径")
            add("lazy.teleporter.safeSearchRadius.desc", "搜索安全落点时使用的水平半径。")
            add("lazy.teleporter.maxSpacesPerPlayer", "每名玩家的最大空间数")
            add("lazy.teleporter.maxSpacesPerPlayer.desc", "每名玩家可拥有的活动封装空间上限；管理员不受限制。")
            add("lazy.repairer", "修复器")
            add("lazy.repairer.desc", "由服务端控制的修复器设置")
            add("lazy.repairer.minimumRepairPercent", "最低修复百分比")
            add(
                "lazy.repairer.minimumRepairPercent.desc",
                "每次按下按钮时，最少修复物品最大耐久的百分比。",
            )
            add("lazy.repairer.maximumRepairPercent", "最高修复百分比")
            add(
                "lazy.repairer.maximumRepairPercent.desc",
                "每次按下按钮时，最多修复物品最大耐久的百分比。",
            )
            LanguageContributions.chinese().forEach(::add)
        }
    }

    private fun addIoSideTranslations(
        add: (String, String) -> Unit,
        top: String,
        topShort: String,
        left: String,
        leftShort: String,
        front: String,
        frontShort: String,
        right: String,
        rightShort: String,
        bottom: String,
        bottomShort: String,
        back: String,
        backShort: String,
    ) {
        listOf(
            "top" to (top to topShort),
            "left" to (left to leftShort),
            "front" to (front to frontShort),
            "right" to (right to rightShort),
            "bottom" to (bottom to bottomShort),
            "back" to (back to backShort),
        ).forEach { (id, names) ->
            add("gui.lazy.io.side.$id", names.first)
            add("gui.lazy.io.side.$id.short", names.second)
        }
    }
}
