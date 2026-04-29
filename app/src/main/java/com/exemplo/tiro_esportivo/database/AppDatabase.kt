package com.exemplo.tiro_esportivo.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.exemplo.tiro_esportivo.database.dao.*
import com.exemplo.tiro_esportivo.database.entities.*

@Database(
    entities = [
        // âœ… IPSC (mantidos - nÃ£o afeta nada)
        Competicao::class,
        Atleta::class,
        Pontuacao::class,
        // âœ… IDSC (adicionados)
        CompeticaoIDSC::class,
        AtletaIDSC::class,
        PontuacaoIDSC::class
    ],
    version = 3, // âœ… ATUALIZADA: De 2 para 3 (adicionar tabelas IDSC)
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    // âœ… IPSC (mantidos - funcionam normalmente)
    abstract fun competicaoDao(): CompeticaoDao
    abstract fun atletaDao(): AtletaDao
    abstract fun pontuacaoDao(): PontuacaoDao

    // âœ… IDSC (adicionados - novos)
    abstract fun competicaoIDSCDao(): CompeticaoIDSCDao
    abstract fun atletaIDSCDao(): AtletaIDSCDao
    abstract fun pontuacaoIDSCDao(): PontuacaoIDSCDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // âœ… MANTIDA: MigraÃ§Ã£o 1 â†’ 2 (remove CPF)
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // SQLite nÃ£o suporta DROP COLUMN diretamente
                // Precisamos recriar a tabela sem a coluna CPF

                // 1. Criar nova tabela sem CPF
                database.execSQL("""
                    CREATE TABLE atletas_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        nome TEXT NOT NULL,
                        telefone TEXT NOT NULL DEFAULT '',
                        sigma TEXT NOT NULL DEFAULT '',
                        cr TEXT NOT NULL DEFAULT '',
                        numeroSerie TEXT NOT NULL DEFAULT '',
                        modelo TEXT NOT NULL DEFAULT '',
                        competicaoId INTEGER NOT NULL
                    )
                """)

                // 2. Copiar dados da tabela antiga (excluindo CPF)
                database.execSQL("""
                    INSERT INTO atletas_new (id, nome, telefone, sigma, cr, numeroSerie, modelo, competicaoId)
                    SELECT id, nome, telefone, sigma, cr, numeroSerie, modelo, competicaoId 
                    FROM atletas
                """)

                // 3. Remover tabela antiga
                database.execSQL("DROP TABLE atletas")

                // 4. Renomear nova tabela
                database.execSQL("ALTER TABLE atletas_new RENAME TO atletas")
            }
        }

        // âœ… NOVA: MigraÃ§Ã£o 2 â†’ 3 (adicionar tabelas IDSC)
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // 1. Criar tabela competicoes_idsc
                database.execSQL("""
                    CREATE TABLE competicoes_idsc (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        nome TEXT NOT NULL,
                        data TEXT NOT NULL,
                        local TEXT NOT NULL DEFAULT '',
                        tipo TEXT NOT NULL DEFAULT 'NACIONAL',
                        nivel TEXT NOT NULL DEFAULT 'NIVEL_1',
                        pistas TEXT NOT NULL DEFAULT '',
                        observacoes TEXT NOT NULL DEFAULT ''
                    )
                """)

                // 2. Criar tabela atletas_idsc
                database.execSQL("""
                    CREATE TABLE atletas_idsc (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        nome TEXT NOT NULL,
                        telefone TEXT NOT NULL DEFAULT '',
                        divisao TEXT NOT NULL,
                        calibre TEXT NOT NULL,
                        numeroArma TEXT NOT NULL DEFAULT '',
                        modelo TEXT NOT NULL DEFAULT '',
                        fabricante TEXT NOT NULL DEFAULT '',
                        fatorDeclarado INTEGER NOT NULL DEFAULT 0,
                        fatorVerificado INTEGER NOT NULL DEFAULT 0,
                        competicaoId INTEGER NOT NULL
                    )
                """)

                // 3. Criar tabela pontuacoes_idsc
                database.execSQL("""
                    CREATE TABLE pontuacoes_idsc (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        atletaId INTEGER NOT NULL,
                        competicaoId INTEGER NOT NULL,
                        pista TEXT NOT NULL,
                        tempoBase REAL NOT NULL DEFAULT 0.0,
                        zona0 INTEGER NOT NULL DEFAULT 0,
                        zona2 INTEGER NOT NULL DEFAULT 0,
                        zona5 INTEGER NOT NULL DEFAULT 0,
                        misses INTEGER NOT NULL DEFAULT 0,
                        eps INTEGER NOT NULL DEFAULT 0,
                        refens INTEGER NOT NULL DEFAULT 0,
                        antidesportiva INTEGER NOT NULL DEFAULT 0,
                        tempoExcedido REAL NOT NULL DEFAULT 0.0,
                        penalidades REAL NOT NULL DEFAULT 0.0,
                        tempoFinal REAL NOT NULL DEFAULT 0.0,
                        dataRegistro TEXT NOT NULL DEFAULT '',
                        observacoes TEXT NOT NULL DEFAULT ''
                    )
                """)
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tiro_esportivo_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3) // âœ… AMBAS as migraÃ§Ãµes
                    .fallbackToDestructiveMigration() // âœ… MANTER: Para casos extremos
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}