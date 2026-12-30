package com.lichvannien.giapha.ui.family

import com.lichvannien.giapha.data.model.FamilyMember
import kotlin.math.max

data class TreePoint(val x: Float, val y: Float)

data class TreePlacement(val member: FamilyMember, val x: Float, val y: Float)

data class TreeLine(val start: TreePoint, val end: TreePoint)

data class FamilyTreeGeometry(
    val placements: List<TreePlacement>,
    val lines: List<TreeLine>,
    val width: Float,
    val height: Float,
)

private data class FamilyUnit(
    val primary: FamilyMember,
    val partner: FamilyMember?,
) {
    val memberIds: Set<String> = setOfNotNull(primary.id, partner?.id)
}

object FamilyTreeLayout {
    const val NODE_WIDTH = 140f
    const val NODE_HEIGHT = 100f
    private const val H_GAP = 18f
    private const val V_GAP = 52f
    private const val ROOT_GAP = 36f
    private const val PADDING = 16f

    fun compute(members: List<FamilyMember>): FamilyTreeGeometry {
        if (members.isEmpty()) return FamilyTreeGeometry(emptyList(), emptyList(), 0f, 0f)
        val byId = members.associateBy { it.id }
        val units = buildRootUnits(members, byId).toMutableList()
        val unitByPrimary = units.associateBy { it.primary.id }.toMutableMap()
        val placed = mutableSetOf<String>()
        val widths = mutableMapOf<String, Float>()
        val placements = mutableListOf<TreePlacement>()
        val lines = mutableListOf<TreeLine>()

        fun primaryParentId(member: FamilyMember): String? =
            member.fatherId?.takeIf { it in byId } ?: member.motherId?.takeIf { it in byId }

        fun memberIdsOf(nodeId: String): Set<String> =
            unitByPrimary[nodeId]?.memberIds ?: setOf(nodeId)

        fun childrenOf(nodeId: String): List<FamilyMember> {
            val parentIds = memberIdsOf(nodeId)
            return members.filter { member ->
                val parent = primaryParentId(member)
                parent != null && parent in parentIds && member.id !in parentIds
            }.sortedWith(compareBy({ it.birthDate?.year ?: Int.MAX_VALUE }, { it.fullName }))
        }

        fun subtreeWidth(id: String, path: Set<String>): Float {
            widths[id]?.let { return it }
            if (id in path) return NODE_WIDTH
            val newPath = path + id
            val children = childrenOf(id).filter { it.id !in newPath }
            val childrenWidth = if (children.isEmpty()) {
                0f
            } else {
                children.sumOf { subtreeWidth(it.id, newPath).toDouble() }.toFloat() +
                    H_GAP * (children.size - 1)
            }
            val width = max(NODE_WIDTH, childrenWidth)
            widths[id] = width
            return width
        }

        fun place(id: String, left: Float, depth: Int, path: Set<String>) {
            if (id in placed) return
            val member = byId[id] ?: return
            val unit = unitByPrimary[id]
            placed += unit?.memberIds ?: setOf(id)
            val path2 = path + id
            val width = widths[id] ?: subtreeWidth(id, path)
            val nodeX = left + (width - NODE_WIDTH) / 2f
            val nodeY = PADDING + depth * (NODE_HEIGHT + V_GAP)
            placements += TreePlacement(member, nodeX, nodeY)

            val children = childrenOf(id).filter { it.id !in placed && it.id !in path2 }
            if (children.isEmpty()) return
            val childWidths = children.map { child ->
                child.id to (widths[child.id] ?: subtreeWidth(child.id, path2))
            }
            val totalChildWidth = childWidths.sumOf { it.second.toDouble() }.toFloat() +
                H_GAP * (children.size - 1)
            var childLeft = left + (width - totalChildWidth) / 2f
            val parentCenterX = nodeX + NODE_WIDTH / 2f
            val parentBottom = nodeY + NODE_HEIGHT
            val midY = parentBottom + V_GAP / 2f
            children.forEach { child ->
                val childWidth = widths[child.id] ?: NODE_WIDTH
                place(child.id, childLeft, depth + 1, path2)
                val childNodeX = childLeft + (childWidth - NODE_WIDTH) / 2f
                val childCenterX = childNodeX + NODE_WIDTH / 2f
                val childTop = PADDING + (depth + 1) * (NODE_HEIGHT + V_GAP)
                lines += TreeLine(TreePoint(parentCenterX, parentBottom), TreePoint(parentCenterX, midY))
                lines += TreeLine(TreePoint(parentCenterX, midY), TreePoint(childCenterX, midY))
                lines += TreeLine(TreePoint(childCenterX, midY), TreePoint(childCenterX, childTop))
                childLeft += childWidth + H_GAP
            }
        }

        var left = PADDING
        units.forEach { unit ->
            val width = subtreeWidth(unit.primary.id, emptySet())
            place(unit.primary.id, left, 0, emptySet())
            left += width + ROOT_GAP
        }

        // Malformed cycles or orphaned references: place whatever is left as extra roots.
        members.filter { it.id !in placed }.forEach { member ->
            if (member.id in placed) return@forEach
            val spouse = member.spouseId?.let(byId::get)?.takeIf { it.id !in placed && it.id != member.id }
            if (spouse != null && primaryParentId(spouse) == null) {
                val extra = FamilyUnit(member, spouse)
                units += extra
                unitByPrimary[member.id] = extra
            } else if (member.spouseId != null && member.spouseId in placed) {
                return@forEach
            }
            val width = subtreeWidth(member.id, emptySet())
            place(member.id, left, 0, emptySet())
            left += width + ROOT_GAP
        }

        val contentRight = placements.maxOfOrNull { it.x + NODE_WIDTH } ?: 0f
        val contentBottom = placements.maxOfOrNull { it.y + NODE_HEIGHT } ?: 0f
        return FamilyTreeGeometry(
            placements = placements,
            lines = lines,
            width = contentRight + PADDING,
            height = contentBottom + PADDING,
        )
    }

    private fun buildRootUnits(
        members: List<FamilyMember>,
        byId: Map<String, FamilyMember>,
    ): List<FamilyUnit> {
        fun hasParents(member: FamilyMember): Boolean =
            (member.fatherId != null && member.fatherId in byId) ||
                (member.motherId != null && member.motherId in byId)

        val roots = members.filter { !hasParents(it) }
            .sortedWith(compareBy({ it.birthDate?.year ?: Int.MAX_VALUE }, { it.fullName }))
            .ifEmpty { members.take(1) }
        val used = mutableSetOf<String>()
        val units = mutableListOf<FamilyUnit>()
        roots.forEach { root ->
            if (root.id in used) return@forEach
            used += root.id
            val spouse = root.spouseId?.let(byId::get)
                ?.takeIf { it.id !in used && it.id != root.id && !hasParents(it) }
            if (spouse != null) used += spouse.id
            units += FamilyUnit(root, spouse)
        }
        return units
    }
}
