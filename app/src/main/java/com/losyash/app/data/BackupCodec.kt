package com.losyash.app.data

import org.json.JSONArray
import org.json.JSONObject

object BackupCodec {
    private const val VERSION = 1

    fun encode(snapshot: RepositorySnapshot): String {
        val root = JSONObject()
            .put("app", "Losyash")
            .put("backupVersion", VERSION)
            .put("createdAt", System.currentTimeMillis())
            .put("walletBalanceKopecks", snapshot.wallet.balanceKopecks)

        val goals = JSONArray()
        snapshot.goals.forEach { goal ->
            goals.put(
                JSONObject()
                    .put("id", goal.id)
                    .put("name", goal.name)
                    .put("emoji", goal.emoji)
                    .put("colorHex", goal.colorHex)
                    .put("savedKopecks", goal.savedKopecks)
                    .put("targetKopecks", goal.targetKopecks)
                    .put("createdAt", goal.createdAt)
                    .put("updatedAt", goal.updatedAt)
                    .put("photoBase64", goal.photoBase64)
            )
        }
        root.put("goals", goals)

        val operations = JSONArray()
        snapshot.operations.forEach { operation ->
            val item = JSONObject()
                .put("id", operation.id)
                .put("kind", operation.kind)
                .put("amountKopecks", operation.amountKopecks)
                .put("details", operation.details)
                .put("createdAt", operation.createdAt)
            operation.goalId?.let { item.put("goalId", it) }
            operation.goalName?.let { item.put("goalName", it) }
            operations.put(item)
        }
        root.put("operations", operations)
        return root.toString(2)
    }

    fun decode(raw: String): BackupData {
        val root = JSONObject(raw)
        require(root.optString("app") == "Losyash") { "Это не резервная копия Losyash" }
        require(root.optInt("backupVersion", -1) == VERSION) { "Версия резервной копии не поддерживается" }

        val goalsJson = root.getJSONArray("goals")
        val goals = buildList {
            for (i in 0 until goalsJson.length()) {
                val item = goalsJson.getJSONObject(i)
                add(
                    GoalEntity(
                        id = item.getLong("id"),
                        name = item.getString("name"),
                        emoji = item.optString("emoji", "🎯"),
                        colorHex = item.optString("colorHex", "#007AFF"),
                        savedKopecks = item.getLong("savedKopecks"),
                        targetKopecks = item.getLong("targetKopecks"),
                        createdAt = item.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = item.optLong("updatedAt", System.currentTimeMillis()),
                        photoBase64 = item.optString("photoBase64").takeIf { it.isNotBlank() }
                    )
                )
            }
        }

        val operationsJson = root.optJSONArray("operations") ?: JSONArray()
        val operations = buildList {
            for (i in 0 until operationsJson.length()) {
                val item = operationsJson.getJSONObject(i)
                add(
                    MoneyOperationEntity(
                        id = item.optLong("id", 0L),
                        kind = item.getString("kind"),
                        amountKopecks = item.getLong("amountKopecks"),
                        goalId = if (item.has("goalId")) item.getLong("goalId") else null,
                        goalName = item.optString("goalName").takeIf { it.isNotBlank() },
                        details = item.optString("details"),
                        createdAt = item.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }

        return BackupData(
            wallet = WalletEntity(balanceKopecks = root.getLong("walletBalanceKopecks")),
            goals = goals,
            operations = operations
        )
    }
}

data class BackupData(
    val wallet: WalletEntity,
    val goals: List<GoalEntity>,
    val operations: List<MoneyOperationEntity>
)
