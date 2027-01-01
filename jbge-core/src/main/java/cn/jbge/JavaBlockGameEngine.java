/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2026 juicefries
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 *
 */

package cn.jbge;

import cn.jbge.api.Identifier;
import cn.jbge.api.ModInitializer;
import cn.jbge.api.Registries;
import cn.jbge.block.Block;
import cn.jbge.block.BlockModel;
import cn.jbge.block.BlockProperties;
import cn.jbge.language.LanguageProvider;
import cn.jbge.language.LanguageType;
import io.github.juicefries.fct.sign.Uninitialized;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public final class JavaBlockGameEngine implements ModInitializer {

    public final static String MOD_ID = Identifier.DEFAULT_NAMESPACE;

    private static final Logger log = LogManager.getLogger(JavaBlockGameEngine.class);

    /**
     * <h2>BlockIDs</h2>
     *
     * <p>
     *     Collection of all block IDs.
     *     <br>
     *     Contains only the corresponding identifier.
     *     <br>
     *     The specific blocks still need to be obtained from the {@link Registries}.
     * </p>
     *
     * @since 0.0.4
     * @see Identifier
     * @see Block
     * @see BlockProperties
     * @author juicefries
     */
    public final static class BlockIDs implements Uninitialized {

        /**
         * Ordinary air block.
         * @since 0.0.4
         * @see Identifier
         * @see Block
         */
        public final static Identifier AIR = id("air");

        /**
         * Grass block, a standard block in a block game.
         * @since 0.0.4
         * @see Identifier
         * @see Block
         */
        public final static Identifier GRASS = id("grass");

        /**
         * A regular dirt block.
         * @since 0.0.4
         * @see Identifier
         * @see Block
         */
        public final static Identifier DIRT = id("dirt");

        /**
         * <h2>Model placeholder block, provided for complex models.</h2>
         *
         * <p>
         *     Used to provide block-occupying capability of the surrounding space for complex models.
         *     <br>
         *     This allows for convenient collision detection, rather than performing complex collision detection for a block within the empty areas around it.
         *     <br>
         *     Each model placeholder block occupies only one position, and its model is determined by the additional model parts declared by the corresponding block.
         *     <br>
         *     If the complexity of the cube's model is only within a single cube, then there is no need to use this cube.
         *     <br>
         *     Only occupy the area extending beyond the block to avoid performing collision detection over a larger range during actual operation.
         * </p>
         *
         * @since 0.0.4
         * @see Identifier
         * @see Block
         * @apiNote In actual operation, the properties of this block are determined by the actual corresponding complex block.
         */
        public final static Identifier MODEL_PLACEHOLDER_BLOCK = id("model_placeholder_block");

        private BlockIDs() {

        }

        public static Block get(Identifier identifier) {
            if (identifier == null) {
                throw new NullPointerException("identifier is null!");
            }
            return Registries.BLOCK.get(identifier);
        }

        private static void register(Identifier identifier,BlockProperties defaultConfig) {
            if (identifier == null) {
                throw new NullPointerException("identifier is null!");
            }
            if (defaultConfig == null) {
                throw new NullPointerException("defaultConfig is null!");
            }

            log.trace("Register block: {} .",identifier);
            BlockProperties properties = BlockProperties.loadFromFile(identifier,defaultConfig);
            log.log(Level.ALL,"Loaded block properties: \n{}",properties.toCode());
            BlockModel model = BlockModel.loadFromFile(identifier);
            Block block = new Block(identifier,properties,model);
            Registries.BLOCK.register(block);
            log.trace("Block: {} registration completed.",identifier);
        }

        private static void register(Identifier identifier) {
            register(identifier,BlockProperties.getRegularBlockProperties());
        }

    }

    public final static class BlockModelIDs implements Uninitialized {

        public final static Identifier COMPLETE = id("complete");
        public final static Identifier EMPTY = id("empty");

        private BlockModelIDs() {

        }

        public static void loadAndRegisterFromFile(Identifier identifier) {
            if (identifier == null) {
                throw new NullPointerException("identifier is null!");
            }
            BlockModel model = BlockModel.loadFromFile(identifier);
            log.trace("Block model loaded from file: {} .",identifier);
            Registries.BLOCK_MODEL.register(model);
            log.trace("Registered cube model: {} .",identifier);
        }

        public static @Nullable BlockModel get(Identifier identifier) {
            if (identifier == null) {
                throw new NullPointerException("identifier is null!");
            }
            return Registries.BLOCK_MODEL.get(identifier);
        }

    }

    public final static class LanguageTypes implements Uninitialized {

        @SuppressWarnings("unused")
        public final static LanguageType ZH_CN = register("zh_cn");
        public final static LanguageType EN_US = register("en_us");

        private static @NonNull LanguageType register(String name) {
            LanguageType type = new LanguageType(name);
            log.trace("Registered language type: {}.",name);
            Registries.LANGUAGE_TYPE.register(type);
            log.trace("Registered language type: {} completed.",type);
            return type;
        }

        private LanguageTypes() {

        }

    }

    public JavaBlockGameEngine() {

    }

    @Override
    public void onInitialize() {
        log.info("Register all standard block models.");
        BlockModelIDs.loadAndRegisterFromFile(BlockModelIDs.EMPTY);
        BlockModelIDs.loadAndRegisterFromFile(BlockModelIDs.COMPLETE);
        log.info("Register all blocks.");
        BlockIDs.register(BlockIDs.AIR);
        BlockIDs.register(BlockIDs.GRASS);
        BlockIDs.register(BlockIDs.MODEL_PLACEHOLDER_BLOCK,BlockProperties.lockoutOf());
        BlockIDs.register(BlockIDs.DIRT);

        log.info("Register the basic language provider.");
        LanguageProvider languageProvider = LanguageProvider.loadFromFile(id("language_provider"));
        Registries.LANGUAGE_PROVIDER.register(languageProvider);



    }


    @Contract("null -> fail")
    private static @NotNull Identifier id(String path) {
        if (path == null) {
            throw new NullPointerException("path is null!");
        }

        return Identifier.withDefaultNamespace(path);
    }

}
