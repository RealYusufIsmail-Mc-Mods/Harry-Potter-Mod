# Programmatic Glow System for Spell Books

## Overview
Spell books use **Java code** to create visual effects instead of requiring multiple texture files!

## What You Need
- **ONE texture for ALL spell books**: `spell_book.png` 
- **NO individual textures needed** - all spell books share the same base texture!
- **NO glow overlay textures needed** - everything is handled in Java!

## How It Works

### 1. Shared Base Texture
All spell books use `spell_book.png`:
- `spell_book_accio` → uses `spell_book.png`
- `spell_book_stupefy` → uses `spell_book.png`
- Future spell books → all use `spell_book.png`

**You only need to create ONE texture file!**

### 2. Enchantment Glint Effect
```java
@Override
public boolean isFoil(ItemStack stack) {
    return true; // Adds Minecraft's enchantment glint
}
```
This gives the spell book a magical shimmering effect for free!

### 3. Color Data in Java
```java
// In HarryPotterItemsInit.java
public static final DeferredItem<Item> SPELL_BOOK_ACCIO = ITEMS.register("spell_book_accio",
    () -> new SpellBookItem(new Item.Properties().stacksTo(1), "accio", 0x00BFFF)); // Blue color

public static final DeferredItem<Item> SPELL_BOOK_STUPEFY = ITEMS.register("spell_book_stupefy",
    () -> new SpellBookItem(new Item.Properties().stacksTo(1), "stupefy", 0xFF4444)); // Red color
```

### 4. Particle Effects When Learning
When you use a spell book, it spawns colored enchantment particles in a circle:
```java
for (int i = 0; i < 40; i++) {
    double angle = (2 * Math.PI * i) / 40;
    // Creates a ring of particles around the player
    serverLevel.sendParticles(ParticleTypes.ENCHANT, ...);
}
```

## Benefits

✅ **ONE Texture Total**: Only need `spell_book.png` - used by ALL spell books!  
✅ **No Duplication**: Don't need spell_book_accio.png, spell_book_stupefy.png, etc.  
✅ **Easy to Modify**: Change colors in Java, no texture edits needed  
✅ **Consistent Look**: All spell books look similar with magical shimmer  
✅ **Dynamic Effects**: Particles spawn when learning spell  
✅ **Future-Proof**: Easy to add more spell books - no new textures needed!  

## Adding New Spell Books

1. **NO new texture needed** - it will automatically use `spell_book.png`
2. Register in HarryPotterItemsInit with a color:
```java
public static final DeferredItem<Item> SPELL_BOOK_NEWSPELL = ITEMS.register("spell_book_newspell",
    () -> new SpellBookItem(new Item.Properties().stacksTo(1), "newspell", 0x00FF00)); // Green
```
3. Add to HarryPotterItemModelProvider:
```java
spellBookItem(HarryPotterItemsInit.SPELL_BOOK_NEWSPELL.get());
```
4. Done! It will use `spell_book.png` automatically.

## Required Textures
```
textures/item/
├── spell_book.png  ← ONE texture for ALL spell books!
├── basic_wand.png
├── phoenix_wand.png
└── ... (other wands)
```

## Color Codes (RGB Hex)
- `0x00BFFF` - Deep Sky Blue (Accio)
- `0xFF4444` - Red (Stupefy)
- `0x00FF00` - Green (healing spells)
- `0xFFFF00` - Yellow (light spells)
- `0x9400D3` - Purple (dark spells)
- `0xFFFFFF` - White (defensive spells)

## Summary
All spell books now share `spell_book.png` as their base texture! The differences come from:
- Enchantment glint (built-in Minecraft effect)
- Color data stored in Java
- Particle effects on use

**You only need ONE spell book texture file total!**

