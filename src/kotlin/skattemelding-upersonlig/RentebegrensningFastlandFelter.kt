package no.skatteetaten.fastsetting.formueinntekt.skattemelding.upersonlig.beregning.kalkyle.kalkyler

import java.math.BigDecimal
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.beregningdsl.dsl.v2.kalkyle.kontekster.GeneriskModellKontekst
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.upersonlig.beregning.modell
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.upersonlig.beregning.modellV5

/**
 * Tilgang til resultatet av rentebegrensning (Fastland) for kalkyler som deles på tvers av inntektsår.
 *
 * Fra og med 2026 er rollen `rentebegrensning` delt i `rentebegrensningFastland` og `rentebegrensningSvalbard`.
 * Eldre år bruker fortsatt `rentebegrensning` (modellV5 har samme generiske nøkler som tidligere år).
 */
internal fun GeneriskModellKontekst.tilleggIInntektSomFoelgeAvRentebegrensningFastland(): BigDecimal? =
    if (inntektsaar.tekniskInntektsaar >= 2026) {
        modell.rentebegrensningFastland.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvRentebegrensning.tall()
    } else {
        modellV5.rentebegrensning.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvRentebegrensning.tall()
    }

internal fun GeneriskModellKontekst.fradragIInntektSomFoelgeAvRentebegrensningFastland(): BigDecimal? =
    if (inntektsaar.tekniskInntektsaar >= 2026) {
        modell.rentebegrensningFastland.beregningsgrunnlagTilleggEllerFradragIInntekt_fradragIInntektSomFoelgeAvRentebegrensning.tall()
    } else {
        modellV5.rentebegrensning.beregningsgrunnlagTilleggEllerFradragIInntekt_fradragIInntektSomFoelgeAvRentebegrensning.tall()
    }
