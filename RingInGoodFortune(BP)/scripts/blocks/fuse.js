import { world, system, ItemStack, CustomComponentParameters } from "@minecraft/server";

function getIgnitingFuseLocations() {
    const stored = world.getDynamicProperty("ignitingfuse");
    if (typeof stored !== "string") return [];

    try {
        const locations = JSON.parse(stored);
        if (Array.isArray(locations)) return locations;
    } catch (error) {
        if (!(error instanceof SyntaxError)) throw error;
    }

    console.warn("Invalid ignitingfuse data; clearing stored fuse locations.");
    return [];
}

world.afterEvents.playerPlaceBlock.subscribe((event)=>{
    const block = event.block;
    if(block.typeId == "ring_in_good_fortune:fuse"){
        block.setPermutation(block.permutation.withState("ring_in_good_fortune:fuse", "initial"));
    }
})

world.afterEvents.playerInteractWithBlock.subscribe((event)=>{
    const block = event.block;
    const itemStack = event.itemStack;
    if(block.typeId == "ring_in_good_fortune:fuse"&&itemStack?.typeId == "minecraft:flint_and_steel"){
        let ignitingfuse=getIgnitingFuseLocations();
        block.setPermutation(block.permutation.withState("ring_in_good_fortune:fuse", "ignite"));
        ignitingfuse.push(block.location);
        world.setDynamicProperty("ignitingfuse", JSON.stringify(ignitingfuse));
    }
})

system.runInterval(()=>{
    if(world.getDynamicProperty("ignitingfuse")==undefined) return;
    const activeFuses = getIgnitingFuseLocations();
    const nextFuses = [];
    for(const location of activeFuses){
       const block = world.getDimension("overworld").getBlock(location);
       if(!block) continue;
       if(block.typeId != "ring_in_good_fortune:fuse"||block.permutation.getState("ring_in_good_fortune:fuse")!="ignite") continue;
       block.setPermutation(block.permutation.withState("ring_in_good_fortune:fuse", "off"));

       for(const neighbor of [block.east(), block.west(), block.north(), block.south()]){
           if(neighbor&&neighbor.typeId == "ring_in_good_fortune:fuse"&&neighbor.permutation.getState("ring_in_good_fortune:fuse")=="initial"){
               neighbor.setPermutation(neighbor.permutation.withState("ring_in_good_fortune:fuse", "ignite"));
               nextFuses.push(neighbor.location);
           }
       }
    }
    world.setDynamicProperty("ignitingfuse", JSON.stringify(nextFuses));
},20)