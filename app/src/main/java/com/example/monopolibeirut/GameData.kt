package com.example.monopolibeirut

object GameData {
    fun getProperties(): List<Property> {
        return listOf(
            Property(0, "START ", 0, 0, "start"),
            Property(1, "Hamra", 100, 20, "normal"),
            Property(2, "CHANCE", 0, 0, "chance"),
            Property(3, "Verdun", 150, 30, "normal"),
            Property(4, "Achrafieh", 180, 35, "normal"),
            Property(5, "JAIL", 0, 0, "jail"),
            Property(6, "Zaytouna", 200, 40, "normal"),
            Property(7, "CHANCE", 0, 0, "chance"),
            Property(8, "Mar Mikhael", 220, 45, "normal"),
            Property(9, "Downtown", 250, 50, "normal"),
            Property(10, "TAX -50$", 0, 0, "tax"),
            Property(11, "Sodeco", 280, 55, "normal"),
            Property(12, "CHANCE", 0, 0, "chance"),
            Property(13, "Badaro", 300, 60, "normal"),
            Property(14, "Raouche", 350, 70, "normal"),
            Property(15, "BONUS +50$", 0, 0, "bonus"),
            Property(16, "Jounieh", 380, 75, "normal"),
            Property(17, "CHANCE", 0, 0, "chance"),
            Property(18, "Byblos", 400, 80, "normal"),
            Property(19, "Kaslik", 450, 90, "normal")
        )
    }

    fun getChanceCards(): List<String> {
        return listOf(
            "Rbe7it 100$",
            "Idfa3 100$",
            "Rbe7it 50$",
            "Idfa3 150$",
            "Rja3 3al START +100$"
        )
    }
}