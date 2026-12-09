import { igniteAt } from "./firecracker.js";
import { LocationInUnloadedChunkError, LocationOutOfWorldBoundariesError, system, world } from "@minecraft/server";

const FUSE = "ring_in_good_fortune:fuse";
const FIRECRACKER = "ring_in_good_fortune:firecracker";
const TNT = "minecraft:tnt";
const IGNITING_FUSE_PROPERTY = "ignitingfuse";
const IGNITERS = new Set([
    "minecraft:flint_and_steel",
    "minecraft:fire_charge",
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
    if (type === FIRECRACKER) return "firecracker";
    if (type === FUSE || type === TNT) return "wire";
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

    if (neighborAt(block, direction, 1)?.typeId === FUSE) return "wire_up";
    if (neighborAt(block, direction, -1)?.typeId === FUSE) return "wire_down";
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
            if (neighbor?.typeId === FUSE) updateConnections(neighbor);
        }
    }
}

system.beforeEvents.startup.subscribe(({ blockComponentRegistry }) => {
    blockComponentRegistry.registerCustomComponent("ring_in_good_fortune:fuse_connections", {
        onTick({ block }) {
            clearFireOnFuse(block);
            updateConnections(block);
        },
    });
});

world.afterEvents.playerPlaceBlock.subscribe(({ block }) => {
    const type = block.typeId;
    if (type === FUSE) updateConnections(block);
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
    if (block.permutation.getState(FUSE) !== "ignite") return;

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

// 打火石/火焰弹会在引线面上直接生成原版火焰方块。用 before 事件拦下这次交互，
// 只把引线切到 ignite 状态；视觉火焰由引线自身的材质/发光负责，火焰方块不落地。
world.beforeEvents.playerInteractWithBlock.subscribe((event) => {
    const block = event.block;
    if (block.typeId !== FUSE) return;

    const held = event.itemStack;
    if (!held || !IGNITERS.has(held.typeId)) return;

    // 引线不吃点燃物品生成的原版火焰，先拦下这次交互。
    event.cancel = true;

    // 已点燃或已烧毁的引线只拦火焰，不再重复点燃。
    if (block.permutation.getState(FUSE) !== "initial") return;

    // before 事件里不能改世界，推迟到下一 tick 点燃。
    const dimension = block.dimension;
    const location = { x: block.location.x, y: block.location.y, z: block.location.z };
    system.run(() => igniteFuse(dimension, location));
});

function igniteFuse(dimension, location) {
    const block = getBlockAt(dimension, location);
    if (!block || block.typeId !== FUSE) return;
    if (block.permutation.getState(FUSE) !== "initial") return;

    block.setPermutation(block.permutation.withState(FUSE, "ignite"));

    const ignitingfuse = getIgnitingFuseLocations().filter((entry) =>
        entry.dimension !== dimension.id
        || entry.x !== location.x
        || entry.y !== location.y
        || entry.z !== location.z);
    ignitingfuse.push({ dimension: dimension.id, x: location.x, y: location.y, z: location.z });
    world.setDynamicProperty(IGNITING_FUSE_PROPERTY, JSON.stringify(ignitingfuse));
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
    if (!neighbor) return undefined;

    const { x, y, z } = neighbor.location;

    if (neighbor.typeId === FIRECRACKER) {
        igniteAt(dimension, { x, y, z });
        return undefined;
    }

    if (neighbor.typeId === TNT) {
        primeTnt(dimension, { x, y, z });
        return undefined;
    }

    if (neighbor.typeId !== FUSE) return undefined;
    if (neighbor.permutation.getState(FUSE) !== "initial") return undefined;

    neighbor.setPermutation(neighbor.permutation.withState(FUSE, "ignite"));
    return { dimension: dimension.id, x, y, z };
}

// 引线燃烧 20 tick 后烧毁，并把火沿着连在一起的引线往下传。
system.runInterval(() => {
    if (world.getDynamicProperty(IGNITING_FUSE_PROPERTY) === undefined) return;

    const nextFuses = [];
    for (const entry of getIgnitingFuseLocations()) {
        const dimension = getDimension(entry.dimension);
        if (!dimension) continue;

        const block = getBlockAt(dimension, entry);
        if (!block || block.typeId !== FUSE) continue;
        if (block.permutation.getState(FUSE) !== "ignite") continue;

        block.setPermutation(block.permutation.withState(FUSE, "off"));

        for (const direction of DIRECTIONS) {
            const state = block.permutation.getState(direction.state);
            if (state === "none") continue;

            const next = igniteConnectedNeighbor(dimension, block, direction, stepFor(state));
            if (next) nextFuses.push(next);
        }
    }

    if (nextFuses.length === 0) {
        world.setDynamicProperty(IGNITING_FUSE_PROPERTY, undefined);
        return;
    }

    world.setDynamicProperty(IGNITING_FUSE_PROPERTY, JSON.stringify(nextFuses));
}, 20);
