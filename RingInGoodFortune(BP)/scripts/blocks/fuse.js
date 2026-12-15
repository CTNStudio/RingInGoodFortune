import { igniteAt } from "./firecracker.js";
import { igniteAt as igniteWaterFirecracker } from "./water_firecracker.js";
import { igniteEntity as igniteFestivalFirework } from "../items/festival_firework.js";
import { igniteEntity as igniteBigFirework } from "../items/big_firework.js";
import { igniteEntity as igniteFirecrackerString } from "../items/firecracker_string.js";
import { registerChainTarget } from "./chain.js";
import { consumeLighter, LIGHTER } from "../lib/lighter.js";
import { LocationInUnloadedChunkError, LocationOutOfWorldBoundariesError, system, world } from "@minecraft/server";

const FUSES = new Set([
    "ring_in_good_fortune:fuse",
    "ring_in_good_fortune:fast_fuse",
    "ring_in_good_fortune:strong_fuse",
]);
const FIRECRACKER = "ring_in_good_fortune:firecracker";
const WATER_FIRECRACKER = "ring_in_good_fortune:water_firecracker";
const TNT = "minecraft:tnt";
const IGNITING_FUSE_PROPERTY = "ignitingfuse";
const BURN_TICKS_BY_TYPE = new Map();
const IGNITERS = new Set([
    "minecraft:flint_and_steel",
    "minecraft:fire_charge",
    LIGHTER,
]);
const FIRE_TYPES = new Set(["minecraft:fire", "minecraft:soul_fire"]);
// 打火石可能把原版火焰点在引线自己这一格、上下格，或贴着引线的四个侧面
const FUSE_FIRE_OFFSETS = [
    { x: 0, y: 0, z: 0 },
    { x: 0, y: 1, z: 0 },
    { x: 0, y: -1, z: 0 },
    { x: 1, y: 0, z: 0 },
    { x: -1, y: 0, z: 0 },
    { x: 0, y: 0, z: 1 },
    { x: 0, y: 0, z: -1 },
];
const DIRECTIONS = [
    { x: 0, z: -1, state: "ring_in_good_fortune:north" },
    { x: 0, z: 1, state: "ring_in_good_fortune:south" },
    { x: 1, z: 0, state: "ring_in_good_fortune:east" },
    { x: -1, z: 0, state: "ring_in_good_fortune:west" },
];
// 同层优先，同层没得连才看上下各一格，避免贴着台阶的引线到处爬坡
const HEIGHTS = [0, 1, -1];

function isFuse(typeId) {
    return FUSES.has(typeId);
}

function getBlockAt(dimension, location) {
    try {
        const block = dimension.getBlock(location);
        return block?.isValid ? block : undefined;
    } catch (error) {
        if (error instanceof LocationInUnloadedChunkError || error instanceof LocationOutOfWorldBoundariesError) {
            return undefined;
        }
        throw error;
    }
}

function neighborAt(block, direction, heightOffset) {
    const { x, y, z } = block.location;
    return getBlockAt(block.dimension, {
        x: x + direction.x,
        y: y + heightOffset,
        z: z + direction.z,
    });
}

function connectionFor(type) {
    if (type === FIRECRACKER || type === WATER_FIRECRACKER) return "firecracker";
    if (isFuse(type) || type === TNT) return "wire";
    return "none";
}

// 同层能连就直接连；同层没有可连的东西时，才接受上下各一格的引线，
// 分别记成 wire_up / wire_down，对应几何里的竖直爬升段。
// 返回 undefined 表示邻居区块未加载，无法确认，保持原有状态等下次 tick。
function resolveConnection(block, direction) {
    const same = neighborAt(block, direction, 0);
    if (!same) return undefined;

    const direct = connectionFor(same.typeId);
    if (direct !== "none") return direct;

    if (isFuse(neighborAt(block, direction, 1)?.typeId)) return "wire_up";
    if (isFuse(neighborAt(block, direction, -1)?.typeId)) return "wire_down";
    return "none";
}

function updateConnections(block) {
    const original = block.permutation;
    let permutation = original;
    for (const direction of DIRECTIONS) {
        const connection = resolveConnection(block, direction);
        if (connection === undefined) continue;

        if (permutation.getState(direction.state) !== connection) {
            permutation = permutation.withState(direction.state, connection);
        }
    }
    if (permutation !== original) block.setPermutation(permutation);
}

function updateNeighborConnections(block) {
    for (const direction of DIRECTIONS) {
        // 上下各一格的引线也会把当前格当成邻居，破/放方块后要一并刷新
        for (const heightOffset of HEIGHTS) {
            const neighbor = neighborAt(block, direction, heightOffset);
            if (neighbor && isFuse(neighbor.typeId)) updateConnections(neighbor);
        }
    }
}

system.beforeEvents.startup.subscribe(({ blockComponentRegistry }) => {
    blockComponentRegistry.registerCustomComponent("ring_in_good_fortune:fuse_connections", {
        onTick({ block }, { params }) {
            const burnTicks = Number(params?.burn_ticks);
            if (Number.isFinite(burnTicks) && burnTicks > 0) {
                BURN_TICKS_BY_TYPE.set(block.typeId, Math.max(1, Math.floor(burnTicks)));
            }
            clearFireOnFuse(block);
            updateConnections(block);
            if (block.permutation.getState("ring_in_good_fortune:fuse") === "ignite") {
                registerIgnitingFuse(block);
            }
        },
    });
});

world.afterEvents.playerPlaceBlock.subscribe(({ block }) => {
    const type = block.typeId;
    if (isFuse(type)) updateConnections(block);
    if (connectionFor(type) !== "none") updateNeighborConnections(block);
});

world.afterEvents.playerBreakBlock.subscribe(({ block, brokenBlockPermutation }) => {
    if (connectionFor(brokenBlockPermutation.type.id) !== "none") updateNeighborConnections(block);
});

function isFire(typeId) {
    return FIRE_TYPES.has(typeId);
}

// 打火石/火焰弹点引线时，原版火焰会落在引线面上或紧贴的格子里。
// 引线燃烧时每次 tick 巡检周围一圈，把原版火焰清掉，
// 保证只显示引线自己的 ignite 材质和发光。
// 未点燃的引线不做清理，免得误删玩家自己放的装饰火。
function clearFireOnFuse(block) {
    if (block.permutation.getState("ring_in_good_fortune:fuse") !== "ignite") return;

    for (const offset of FUSE_FIRE_OFFSETS) {
        const target = getBlockAt(block.dimension, {
            x: block.location.x + offset.x,
            y: block.location.y + offset.y,
            z: block.location.z + offset.z,
        });
        if (target && isFire(target.typeId)) target.setType("minecraft:air");
    }
}

function getIgnitingFuseLocations() {
    const stored = world.getDynamicProperty(IGNITING_FUSE_PROPERTY);
    if (typeof stored !== "string") return [];

    let parsed;
    try {
        parsed = JSON.parse(stored);
    } catch (error) {
        if (!(error instanceof SyntaxError)) throw error;
        parsed = undefined;
    }

    if (Array.isArray(parsed)) return parsed.filter(isStoredLocation);

    console.warn("Invalid ignitingfuse data; clearing stored fuse locations.");
    return [];
}

function isStoredLocation(entry) {
    return entry !== null
        && typeof entry === "object"
        && typeof entry.dimension === "string"
        && Number.isFinite(entry.x)
        && Number.isFinite(entry.y)
        && Number.isFinite(entry.z);
}

function getDimension(id) {
    try {
        return world.getDimension(id);
    } catch {
        // 存档里的维度可能来自已删除的自定义维度
        return undefined;
    }
}

function locationMatches(entry, dimensionId, location) {
    return entry.dimension === dimensionId
        && entry.x === location.x
        && entry.y === location.y
        && entry.z === location.z;
}

// 保存每一段引线各自剩余的燃烧 tick，兼容旧版只存坐标的队列。
function registerIgnitingFuse(block) {
    const burnTicks = BURN_TICKS_BY_TYPE.get(block.typeId);
    if (!burnTicks) return;

    const location = block.location;
    const entries = getIgnitingFuseLocations();
    const existing = entries.find((entry) => locationMatches(entry, block.dimension.id, location));
    if (Number.isFinite(existing?.remaining)) return;

    const remaining = burnTicks;
    if (existing) {
        existing.remaining = remaining;
    } else {
        entries.push({
            dimension: block.dimension.id,
            x: location.x,
            y: location.y,
            z: location.z,
            remaining,
        });
    }
    world.setDynamicProperty(IGNITING_FUSE_PROPERTY, JSON.stringify(entries));
}

// 打火石/火焰弹会在引线面上直接生成原版火焰方块。用 before 事件拦下这次交互，
// 只把引线切到 ignite 状态；视觉火焰由引线自身的材质/发光负责，火焰方块不落地。
world.beforeEvents.playerInteractWithBlock.subscribe((event) => {
    const block = event.block;
    if (!isFuse(block.typeId)) return;

    const held = event.itemStack;
    if (!held || !IGNITERS.has(held.typeId)) return;

    // 引线不吃点燃物品生成的原版火焰，先拦下这次交互。
    event.cancel = true;

    // 已点燃或已烧毁的引线只拦火焰，不再重复点燃。
    if (block.permutation.getState("ring_in_good_fortune:fuse") !== "initial") return;

    // before 事件里不能改世界，推迟到下一 tick 点燃。
    const player = event.player;
    const dimension = block.dimension;
    const location = { x: block.location.x, y: block.location.y, z: block.location.z };
    system.run(() => {
        if (igniteFuse(dimension, location) && held.typeId === LIGHTER) consumeLighter(player);
    });
});

export function igniteFuse(dimension, location) {
    const block = getBlockAt(dimension, location);
    if (!block || !isFuse(block.typeId)) return false;
    if (block.permutation.getState("ring_in_good_fortune:fuse") !== "initial") return false;

    block.setPermutation(block.permutation.withState("ring_in_good_fortune:fuse", "ignite"));
    registerIgnitingFuse(block);
    return true;
}

// 引线烧到 TNT 时按原版方式点燃：清掉方块，换成会自行爆炸的 tnt 实体
function primeTnt(dimension, location) {
    const block = getBlockAt(dimension, location);
    if (!block || block.typeId !== TNT) return;

    const center = { x: location.x + 0.5, y: location.y, z: location.z + 0.5 };
    block.setType("minecraft:air");
    dimension.spawnEntity("minecraft:tnt", center);
    dimension.playSound("random.fuse", center);
}

// 状态值决定这一路要跨几层：wire_up 连上一格，wire_down 连下一格
function stepFor(state) {
    if (state === "wire_up") return 1;
    if (state === "wire_down") return -1;
    return 0;
}

// 火烧完一段引线后，往四个方向继续传：接引线就点亮，接鞭炮就点燃，接 TNT 就引爆。
function igniteConnectedNeighbor(dimension, block, direction, heightOffset) {
    const neighbor = getBlockAt(dimension, {
        x: block.location.x + direction.x,
        y: block.location.y + heightOffset,
        z: block.location.z + direction.z,
    });
    if (!neighbor) return;

    const { x, y, z } = neighbor.location;

    if (neighbor.typeId === FIRECRACKER) {
        igniteAt(dimension, { x, y, z });
        return;
    }

    if (neighbor.typeId === WATER_FIRECRACKER) {
        igniteWaterFirecracker(dimension, { x, y, z });
        return;
    }

    if (neighbor.typeId === TNT) {
        primeTnt(dimension, { x, y, z });
        return;
    }

    if (!isFuse(neighbor.typeId)) return;
    if (neighbor.permutation.getState("ring_in_good_fortune:fuse") !== "initial") return;

    neighbor.setPermutation(neighbor.permutation.withState("ring_in_good_fortune:fuse", "ignite"));
}

// 烟花/挂鞭是实体，不再是方块：引线烧完时点燃这一格及相邻格里的道具实体
// （对齐 Java FuseWireBlockEntity.activateTargetEntity）
const ENTITY_IGNITERS = new Map([
    ["ring_in_good_fortune:festival_firework", igniteFestivalFirework],
    ["ring_in_good_fortune:big_firework", igniteBigFirework],
    ["ring_in_good_fortune:firecracker_string", igniteFirecrackerString],
]);

function igniteNearbyEntities(dimension, location) {
    const center = { x: location.x + 0.5, y: location.y + 0.5, z: location.z + 0.5 };
    for (const entity of dimension.getEntities({ location: center, maxDistance: 1.2 })) {
        if (!entity.isValid) continue;
        const ignite = ENTITY_IGNITERS.get(entity.typeId);
        if (ignite) ignite(dimension, entity);
    }
}

// 每 tick 扣除各段引线自己的燃烧时间，不同速度的引线混接时仍按 JSON 配置传播。
system.runInterval(() => {
    const entries = getIgnitingFuseLocations();
    if (entries.length === 0) return;

    const remainingFuses = [];
    for (const entry of entries) {
        const dimension = getDimension(entry.dimension);
        if (!dimension) continue;

        const block = getBlockAt(dimension, entry);
        if (!block || !isFuse(block.typeId)) continue;
        if (block.permutation.getState("ring_in_good_fortune:fuse") !== "ignite") continue;

        if (!Number.isFinite(entry.remaining)) {
            remainingFuses.push(entry);
            continue;
        }
        entry.remaining -= 1;
        if (entry.remaining > 0) {
            remainingFuses.push(entry);
            continue;
        }

        block.setPermutation(block.permutation.withState("ring_in_good_fortune:fuse", "off"));
        for (const direction of DIRECTIONS) {
            const state = block.permutation.getState(direction.state);
            if (state !== "none") igniteConnectedNeighbor(dimension, block, direction, stepFor(state));
        }
        igniteNearbyEntities(dimension, block.location);
    }

    world.setDynamicProperty(
        IGNITING_FUSE_PROPERTY,
        remainingFuses.length === 0 ? undefined : JSON.stringify(remainingFuses),
    );
}, 1);

// 引线只参与"被引燃"，没有直爆形态
for (const typeId of FUSES) {
    registerChainTarget(typeId, { ignite: igniteFuse, igniteChance: 0.5 });
}
