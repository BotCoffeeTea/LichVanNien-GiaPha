package com.lichvannien.giapha.data

/**
 * Vietnamese kinship terms between two members of a family tree, with three regional variants.
 *
 * The model stores a married-in spouse as a member with `spouseOfId` pointing at the blood-line
 * member and typically no recorded parents. Ancestor walks therefore follow such a spouse at the
 * same generational distance, keeping in-law generations aligned with the blood line.
 */
internal object KinshipCalculator {
    private data class AncestorGraph(val depths: Map<String, Int>, val childOnPath: Map<String, String>)

    private fun parentTerm(gender: String, region: String): String = when (region) {
        "nam" -> if (gender == "nu") "Má" else "Ba"
        "trung" -> if (gender == "nu") "Mẹ" else "Bố"
        else -> if (gender == "nu") "Mẹ" else "Bố"
    }

    private fun parentIds(member: Member): Set<String> = buildSet {
        member.parentId?.let { add(it) }
        member.motherId?.let { add(it) }
    }

    private fun isOlder(a: Member, b: Member): Boolean {
        val ay = a.birthYear
        val by = b.birthYear
        if (ay != null && by != null && ay != by) return ay < by
        if (a.birthOrder != b.birthOrder) return a.birthOrder < b.birthOrder
        return false
    }

    private fun buildAncestorGraph(member: Member, byId: Map<String, Member>): AncestorGraph {
        val depths = LinkedHashMap<String, Int>()
        val childOnPath = LinkedHashMap<String, String>()
        val queue = ArrayDeque<Pair<Member, Int>>()
        val seen = HashSet<String>()
        seen.add(member.id)
        queue.add(member to 0)
        while (queue.isNotEmpty()) {
            val (current, depth) = queue.removeFirst()
            val parents = ArrayList<Member>(2)
            current.parentId?.let { byId[it] }?.let { parents.add(it) }
            current.motherId?.let { byId[it] }?.let { if (it.id != current.parentId) parents.add(it) }
            if (parents.isNotEmpty()) {
                for (parent in parents) {
                    if (seen.add(parent.id)) {
                        depths[parent.id] = depth + 1
                        childOnPath[parent.id] = current.id
                        queue.add(parent to depth + 1)
                    }
                }
            } else {
                val spouse = current.spouseOfId?.let { byId[it] }
                if (spouse != null && seen.add(spouse.id)) {
                    depths[spouse.id] = depth
                    childOnPath[spouse.id] = current.id
                    queue.add(spouse to depth)
                }
            }
        }
        return AncestorGraph(depths, childOnPath)
    }

    private fun siblingResult(targetIsFemale: Boolean): GiaPhaHelpers.KinshipResult = if (targetIsFemale) {
        GiaPhaHelpers.KinshipResult("Chị/Em gái", "Em/Chị gái", "Chị/Em gái")
    } else {
        GiaPhaHelpers.KinshipResult("Anh/Em trai", "Em/Anh trai", "Anh/Em trai")
    }

    private fun youngerGenerationTerm(
        viewer: Member,
        viewerIsFemale: Boolean,
        targetIsFemale: Boolean,
        diff: Int,
        commonId: String,
        targetGraph: AncestorGraph,
        byId: Map<String, Member>,
    ): GiaPhaHelpers.KinshipResult {
        if (diff == 1) {
            val targetParent = targetGraph.childOnPath[commonId]?.let { byId[it] }
            val targetParentIsMale = targetParent?.gender != "nu"
            val call = if (targetIsFemale) "Cháu gái" else "Cháu trai"
            val self = if (!viewerIsFemale) {
                if (targetParentIsMale) {
                    if (targetParent != null && isOlder(viewer, targetParent)) "Bác" else "Chú"
                } else "Cậu"
            } else {
                if (targetParentIsMale) {
                    if (targetParent != null && isOlder(viewer, targetParent)) "Bác gái" else "Cô"
                } else "Dì"
            }
            return GiaPhaHelpers.KinshipResult(call, self, self)
        }
        val call = if (diff == 2) {
            if (targetIsFemale) "Cháu gái" else "Cháu trai"
        } else {
            if (targetIsFemale) "Chắt gái" else "Chắt trai"
        }
        val self = if (diff == 2) {
            if (viewerIsFemale) "Bà" else "Ông"
        } else {
            if (viewerIsFemale) "Cụ bà" else "Cụ ông"
        }
        return GiaPhaHelpers.KinshipResult(call, self, call)
    }

    private fun olderGenerationTerm(
        viewerIsFemale: Boolean,
        target: Member,
        targetIsFemale: Boolean,
        diff: Int,
        commonId: String,
        viewerGraph: AncestorGraph,
        byId: Map<String, Member>,
    ): GiaPhaHelpers.KinshipResult {
        if (diff == -1) {
            val viewerParent = viewerGraph.childOnPath[commonId]?.let { byId[it] }
            val paternalSide = viewerParent?.gender != "nu"
            val older = viewerParent != null && isOlder(target, viewerParent)
            val call = when {
                !paternalSide -> if (targetIsFemale) "Dì" else "Cậu"
                targetIsFemale -> if (older) "Bác gái" else "Cô"
                else -> if (older) "Bác" else "Chú"
            }
            val reverse = if (viewerIsFemale) "Cháu gái" else "Cháu trai"
            return GiaPhaHelpers.KinshipResult(call, "Cháu", reverse)
        }
        val call = if (diff == -2) {
            if (targetIsFemale) "Bà" else "Ông"
        } else {
            if (targetIsFemale) "Cụ bà" else "Cụ ông"
        }
        val self = if (diff == -2) "Cháu" else "Chắt"
        return GiaPhaHelpers.KinshipResult(call, self, call)
    }

    private fun fallbackKinship(
        viewerIsFemale: Boolean,
        target: Member,
        targetIsFemale: Boolean,
        genDiff: Int,
        region: String,
    ): GiaPhaHelpers.KinshipResult {
        fun descendantTerm(): String = when {
            genDiff == 1 -> if (targetIsFemale) "Con gái" else "Con trai"
            genDiff == 2 -> if (targetIsFemale) "Cháu gái" else "Cháu trai"
            else -> if (targetIsFemale) "Chắt gái" else "Chắt trai"
        }
        return when {
            genDiff <= -3 -> GiaPhaHelpers.KinshipResult(if (targetIsFemale) "Cụ bà" else "Cụ ông", "Chắt", "Chắt")
            genDiff == -2 -> GiaPhaHelpers.KinshipResult(if (targetIsFemale) "Bà" else "Ông", "Cháu", "Cháu")
            genDiff == -1 -> GiaPhaHelpers.KinshipResult(
                parentTerm(target.gender, region),
                if (viewerIsFemale) "Con gái" else "Con trai",
                if (viewerIsFemale) "Con gái" else "Con trai"
            )
            genDiff == 0 -> siblingResult(targetIsFemale)
            genDiff == 1 -> GiaPhaHelpers.KinshipResult(
                descendantTerm(),
                parentTerm(if (viewerIsFemale) "nu" else "nam", region),
                descendantTerm()
            )
            else -> GiaPhaHelpers.KinshipResult(
                descendantTerm(),
                if (viewerIsFemale) "Bà" else "Ông",
                descendantTerm()
            )
        }
    }

    fun calculate(
        viewer: Member?,
        target: Member?,
        members: List<Member>,
        region: String,
    ): GiaPhaHelpers.KinshipResult? {
        if (viewer == null || target == null) return null
        if (viewer.id == target.id) return GiaPhaHelpers.KinshipResult("Chính bạn", "Bạn", "Chính bạn")
        val byId = members.associateBy { it.id }
        val viewerIsFemale = viewer.gender == "nu"
        val targetIsFemale = target.gender == "nu"

        // Quan hệ trực tiếp: vợ/chồng, cha/mẹ (kể cả bố mẹ bên vợ/chồng), con và con dâu/rể.
        if (target.spouseOfId == viewer.id || viewer.spouseOfId == target.id) {
            val call = if (targetIsFemale) "Vợ" else "Chồng"
            val self = if (viewerIsFemale) "Vợ" else "Chồng"
            return GiaPhaHelpers.KinshipResult(call, self, call)
        }
        val viewerSpouse = viewer.spouseOfId?.let { byId[it] }
        val viewerParents = parentIds(viewer)
        val spouseParents = viewerSpouse?.let { parentIds(it) } ?: emptySet()
        val isParentLike = target.id in viewerParents ||
            target.id in spouseParents ||
            (target.spouseOfId != null && target.spouseOfId in viewerParents)
        if (isParentLike) {
            return GiaPhaHelpers.KinshipResult(parentTerm(target.gender, region), "Con", "Con")
        }
        val childIds = buildSet {
            members.forEach { candidate ->
                if (candidate.id == viewer.id) return@forEach
                if (candidate.parentId == viewer.id || candidate.motherId == viewer.id) add(candidate.id)
                if (viewerSpouse != null &&
                    (candidate.parentId == viewerSpouse.id || candidate.motherId == viewerSpouse.id)
                ) {
                    add(candidate.id)
                }
            }
        }
        val parentSelfTerm = parentTerm(if (viewerIsFemale) "nu" else "nam", region)
        if (target.id in childIds) {
            val call = if (targetIsFemale) "Con gái" else "Con trai"
            return GiaPhaHelpers.KinshipResult(call, parentSelfTerm, call)
        }
        if (target.spouseOfId != null && target.spouseOfId in childIds) {
            val call = if (targetIsFemale) "Con dâu" else "Con rể"
            return GiaPhaHelpers.KinshipResult(call, parentSelfTerm, call)
        }

        val viewerGraph = buildAncestorGraph(viewer, byId)
        val targetGraph = buildAncestorGraph(target, byId)
        val va = viewerGraph.depths
        val ta = targetGraph.depths
        val common = va.keys.intersect(ta.keys).minByOrNull { va[it]!! + ta[it]!! }
        if (common != null) {
            val upViewer = va[common] ?: 0
            val upTarget = ta[common] ?: 0
            val diff = upTarget - upViewer
            return when {
                diff == 0 -> siblingResult(targetIsFemale)
                diff > 0 -> youngerGenerationTerm(
                    viewer, viewerIsFemale, targetIsFemale, diff, common, targetGraph, byId,
                )
                else -> olderGenerationTerm(
                    viewerIsFemale, target, targetIsFemale, diff, common, viewerGraph, byId,
                )
            }
        }
        val genDiff = target.generation - viewer.generation
        return fallbackKinship(viewerIsFemale, target, targetIsFemale, genDiff, region)
    }
}
