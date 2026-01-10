# Quick Fix: Remove Old Light Blocks

If you're upgrading from the old Lumos system, you need to clean up the thousands of light blocks that accumulated.

## Option 1: Start Fresh (Easiest)
Delete your world and create a new one. This ensures zero leftover light blocks.

## Option 2: Use Commands (In-Game)

### If you have WorldEdit:
```
//replace light air
```

### Using vanilla commands:
```bash
# Clear light blocks in a 200x200 area around you
/fill ~-100 0 ~-100 ~100 256 ~100 air replace light

# If you're in different locations, run this multiple times:
/tp 0 100 0
/fill ~-100 0 ~-100 ~100 256 ~100 air replace light

/tp 1000 100 0  
/fill ~-100 0 ~-100 ~100 256 ~100 air replace light

/tp 0 100 1000
/fill ~-100 0 ~-100 ~100 256 ~100 air replace light

# etc...
```

## Option 3: Server Restart

1. Stop server
2. Install new mod version
3. Start server
4. All players disconnect/rejoin
5. Old light blocks will eventually unload
6. New system uses zero blocks

## Verification

After cleanup, check logs for:
- NO "Resizing spatial lookup" messages
- NO lag warnings
- Smooth performance

You're good to go! 🎉

