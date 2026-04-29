// File: database/AppDatabase.kt
package com.exemplo.tiro_esportivo.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context
import com.exemplo.tiro_esportivo.database.dao.*
import com.exemplo.tiro_esportivo.database.entities.*

@Database(
    entities = [
        // Entidades IPSC originais
        Competicao::class,
        Atleta::class,
        Pontuacao::class,

        // Entidades IDSC
        CompeticaoIDSC::class,
        AtletaIDSC::class,
        PontuacaoIDSC::class,

        // Novas entidades de Chaveamento
        TorneioChaveamento::class,
        ParticipanteTorneio::class,
        Duelo::class,
        ResultadoPerdedor::class
    ],
    version = 4, // Incrementado para incluir novas tabelas
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    // DAOs IPSC originais
    abstract fun competicaoDao(): CompeticaoDao
    abstract fun atletaDao(): AtletaDao
    abstract fun pontuacaoDao(): PontuacaoDao

    // DAOs IDSC
    abstract fun competicaoIDSCDao(): CompeticaoIDSCDao
    abstract fun atletaIDSCDao(): AtletaIDSCDao
    abstract fun pontuacaoIDSCDao(): PontuacaoIDSCDao

    // Novos DAOs de Chaveamento
    abstract fun torneioChaveamentoDao(): TorneioChaveamentoDao
    abstract fun participanteTorneioDao(): ParticipanteTorneioDao
    abstract fun dueloDao(): DueloDao
    abstract fun resultadoPerdedorDao(): ResultadoPerdedorDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Migration da versão 1 para 2 (criando tabelas básicas IPSC)
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Criar tabelas básicas IPSC
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS `competicoes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `nome` TEXT NOT NULL,
                        `data` TEXT NOT NULL,
                        `local` TEXT NOT NULL,
                        `modalidades` TEXT NOT NULL
                    )
                """)

                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS `atletas` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `nome` TEXT NOT NULL,
                        `telefone` TEXT NOT NULL,
                        `sigma` TEXT NOT NULL,
                        `cr` TEXT NOT NULL,
                        `numeroSerie` TEXT NOT NULL,
                        `modelo` TEXT NOT NULL,
                        `competicaoId` INTEGER NOT NULL
                    )
                """)

                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS `pontuacoes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `atletaId` INTEGER NOT NULL,
                        `competicaoId` INTEGER NOT NULL,
                        `modalidade` TEXT NOT NULL,
                        `targetA` INTEGER NOT NULL,
                        `targetC` INTEGER NOT NULL,
                        `targetD` INTEGER NOT NULL,
                        `metaisAcertados` INTEGER NOT NULL,
                        `metaisTotal` INTEGER NOT NULL,
                        `misses` INTEGER NOT NULL,
                        `noShoots` INTEGER NOT NULL,
                        `extraPenalties` INTEGER NOT NULL,
                        `tempo` REAL NOT NULL,
                        `pontosTotais` INTEGER NOT NULL,
                        `fator` REAL NOT NULL
                    )
                """)
            }
        }

        // Migration da versão 2 para 3 (adicionando tabelas IDSC)
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Criar tabelas IDSC
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS `competicoes_idsc` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `nome` TEXT NOT NULL,
                        `data` TEXT NOT NULL,
                        `local` TEXT NOT NULL,
                        `tipo` TEXT NOT NULL,
                        `nivel` TEXT NOT NULL,
                        `pistas` TEXT NOT NULL,
                        `observacoes` TEXT NOT NULL
                    )
                """)

                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS `atletas_idsc` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `nome` TEXT NOT NULL,
                        `telefone` TEXT NOT NULL,
                        `divisao` TEXT NOT NULL,
                        `calibre` TEXT NOT NULL,
                        `numeroArma` TEXT NOT NULL,
                        `modelo` TEXT NOT NULL,
                        `fabricante` TEXT NOT NULL,
                        `fatorDeclarado` INTEGER NOT NULL,
                        `fatorVerificado` INTEGER NOT NULL,
                        `competicaoId` INTEGER NOT NULL
                    )
                """)

                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS `pontuacoes_idsc` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `atletaId` INTEGER NOT NULL,
                        `competicaoId` INTEGER NOT NULL,
                        `pista` TEXT NOT NULL,
                        `tempoBase` REAL NOT NULL,
                        `zona0` INTEGER NOT NULL,
                        `zona2` INTEGER NOT NULL,
                        `zona5` INTEGER NOT NULL,
                        `misses` INTEGER NOT NULL,
                        `eps` INTEGER NOT NULL,
                        `refens` INTEGER NOT NULL,
                        `antidesportiva` INTEGER NOT NULL,
                        `tempoExcedido` REAL NOT NULL,
                        `penalidades` REAL NOT NULL,
                        `tempoFinal` REAL NOT NULL,
                        `dataRegistro` TEXT NOT NULL,
                        `observacoes` TEXT NOT NULL
                    )
                """)
            }
        }

        // Migration da versão 3 para 4 (adicionando tabelas de chaveamento)
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Criar tabela de torneios_chaveamento
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS `torneios_chaveamento` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `nome` TEXT NOT NULL,
                        `modalidade` TEXT NOT NULL,
                        `dataInicio` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `numeroParticipantes` INTEGER NOT NULL,
                        `tipoEliminacao` TEXT NOT NULL,
                        `melhorDe` INTEGER NOT NULL,
                        `campeaoId` INTEGER,
                        `viceCampeaoId` INTEGER,
                        `terceiroId` INTEGER,
                        `observacoes` TEXT NOT NULL,
                        `temRepescagem` INTEGER NOT NULL DEFAULT 0,
                        `atletaComByeId` INTEGER,
                        `melhorPerdedorId` INTEGER,
                        `faseRepescagemCompleta` INTEGER NOT NULL DEFAULT 0
                    )
                """)

                // Criar tabela de participantes_torneio
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS `participantes_torneio` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `torneioId` INTEGER NOT NULL,
                        `atletaId` INTEGER NOT NULL,
                        `nomeAtleta` TEXT NOT NULL,
                        `posicaoSorteio` INTEGER NOT NULL,
                        `eliminado` INTEGER NOT NULL DEFAULT 0,
                        `posicaoFinal` INTEGER,
                        `isBye` INTEGER NOT NULL DEFAULT 0,
                        `isRepescado` INTEGER NOT NULL DEFAULT 0,
                        `temBye` INTEGER NOT NULL DEFAULT 0,
                        `melhorPerdedor` INTEGER NOT NULL DEFAULT 0,
                        `aguardandoRepescagem` INTEGER NOT NULL DEFAULT 0,
                        `fase` TEXT NOT NULL DEFAULT 'PRIMEIRA_RODADA'
                    )
                """)

                // Criar tabela de duelos
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS `duelos` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `torneioId` INTEGER NOT NULL,
                        `fase` TEXT NOT NULL,
                        `numeroRodada` INTEGER NOT NULL DEFAULT 1,
                        `atleta1Id` INTEGER NOT NULL,
                        `atleta1Nome` TEXT NOT NULL,
                        `atleta2Id` INTEGER NOT NULL,
                        `atleta2Nome` TEXT NOT NULL,
                        `vencedorId` INTEGER,
                        `pontuacaoAtleta1` REAL,
                        `pontuacaoAtleta2` REAL,
                        `tempoAtleta1` REAL,
                        `tempoAtleta2` REAL,
                        `status` TEXT NOT NULL,
                        `dataHora` TEXT NOT NULL,
                        `tipoEspecial` TEXT,
                        `observacao` TEXT,
                        `dataHoraCriacao` TEXT NOT NULL DEFAULT ''
                    )
                """)

                // Criar tabela de resultados_perdedores
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS `resultados_perdedores` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `torneioId` INTEGER NOT NULL,
                        `dueloId` INTEGER NOT NULL,
                        `atletaId` INTEGER NOT NULL,
                        `nomeAtleta` TEXT NOT NULL,
                        `pontuacao` REAL NOT NULL,
                        `tempo` REAL NOT NULL,
                        `fase` TEXT NOT NULL,
                        `modalidade` TEXT NOT NULL DEFAULT 'IPSC',
                        `melhorPerdedor` INTEGER NOT NULL DEFAULT 0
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
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigration() // Remove em produção
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}