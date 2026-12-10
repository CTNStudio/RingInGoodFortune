import { world } from "@minecraft/server";

// 爆炸连锁：一次爆炸之后，附近的可燃方块按概率被点着或直接引爆。
// 各模块自己在加载时注册，本模块不反向依赖任何玩法模块，避免循环 import。
const chainTargets = new Map();

// Java 分支 FirecrackerExplosion 的连锁概率：50% 引燃、30% 直爆
const CHAIN_RADIUS = 4;
const DETONATE_CHANCE = 0.3;
const IGNITE_CHANCE = 0.5;

export function registerChainTarget(typeId, handlers) {
    chainTargets.set(typeId, handlers);
}

// 区块未加载或落在世界边界外时 getBlock 会抛错，这一格直接当作没有东西
function getBlockOrUndefined(dimension, x, y, z) {
    try {
        return dimension.getBlock({ x, y, z });
    } catch {
        return undefined;
    }
}

// 由引发爆炸的模块在爆点调用
export function notifyExplosion(dimension, center) {
    // 爆点坐标是浮点，取整后再扫描；纵向先夹到世界高度范围内，避免整段无效循环
    const originX = Math.floor(center.x);
    const originY = Math.floor(center.y);
    const originZ = Math.floor(center.z);
    const heightRange = dimension.heightRange;

    for (let dx = -CHAIN_RADIUS; dx <= CHAIN_RADIUS; dx++) {
        for (let dz = -CHAIN_RADIUS; dz <= CHAIN_RADIUS; dz++) {
            for (let dy = -CHAIN_RADIUS; dy <= CHAIN_RADIUS; dy++) {
                const y = originY + dy;
                if (y < heightRange.min || y > heightRange.max) continue;

                const target = getBlockOrUndefined(dimension, originX + dx, y, originZ + dz);
                if (!target) continue;

                const handlers = chainTargets.get(target.typeId);
                if (!handlers) continue;

                const roll = Math.random();
                const detonateChance = handlers.detonateChance ?? DETONATE_CHANCE;
                const igniteChance = handlers.igniteChance ?? IGNITE_CHANCE;

                if (handlers.detonate && roll < detonateChance) {
                    handlers.detonate(dimension, target.location);
                } else if (roll < detonateChance + igniteChance) {
                    handlers.ignite(dimension, target.location);
                }
            }
        }
    }
}
