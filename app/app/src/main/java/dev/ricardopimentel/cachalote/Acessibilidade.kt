package dev.ricardopimentel.cachalote

import android.content.Context

/**
 * Liga o serviço de acessibilidade do Cachalote por `settings secure`.
 *
 * No modo root (e no Shizuku, que corre como shell) a app tem o privilégio que o `adb shell`
 * também tem, por isso não vale a pena obrigar o utilizador a ir a Definições → Acessibilidade
 * todas as vezes que o Android desliga o serviço (reinstalação da app, force-stop, etc.).
 *
 * A lista de serviços já ligados é preservada: acrescenta-se o nosso ao fim, sem apagar os dos
 * outros serviços de acessibilidade que o utilizador tenha.
 */
object Acessibilidade {

    fun componente(ctx: Context): String =
        "${ctx.packageName}/${CachaloteAccessibilityService::class.java.name}"

    fun comandoLigar(ctx: Context): String {
        val svc = componente(ctx)
        return "atual=\$(settings get secure enabled_accessibility_services); " +
            "if [ \"\$atual\" = \"null\" ] || [ -z \"\$atual\" ]; then atual='$svc'; " +
            "else case \":\$atual:\" in *\":$svc:\"*) ;; *) atual=\"\$atual:$svc\";; esac; fi; " +
            "settings put secure enabled_accessibility_services \"\$atual\"; " +
            "settings put secure accessibility_enabled 1"
    }

    suspend fun ligarComRoot(ctx: Context): Result<String> =
        RootShell.run(comandoLigar(ctx), 20)

    suspend fun ligarComShizuku(ctx: Context): Result<String> =
        runCatching { ShizukuBridge.runOuFalha(comandoLigar(ctx), 30) }
}
