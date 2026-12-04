package no.skatteetaten.fastsetting.formueinntekt.skattemelding.selskapsmelding.sdf.beregning.kalkyler

import java.math.BigDecimal
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.beregningdsl.dsl.v2.kalkyle.kontekster.GeneriskModellKontekst
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.mapping.domenemodell.KodeVerdi
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.selskapsmelding.sdf.modell
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.selskapsmelding.sdf.modellV4

/**
 *
 * Fra og med 2026 er rollen `rentebegrensning` delt i `rentebegrensningFastland` og `rentebegrensningSvalbard`.
 */
internal fun GeneriskModellKontekst.tilleggOgFradragPgaRentebegrensningFastland(vararg deltakerroller: KodeVerdi): BigDecimal? =
    if (inntektsaar.tekniskInntektsaar >= 2026) {
        forekomsterAv(modell.rentebegrensningFastland) der {
            forekomstType.deltakerrolle likEnAv deltakerroller.toList()
        } summerVerdiFraHverForekomst {
            forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsTilleggIInntekt -
                forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsFradragIInntekt
        }
    } else {
        forekomsterAv(modellV4.rentebegrensning) der {
            forekomstType.deltakerrolle likEnAv deltakerroller.toList()
        } summerVerdiFraHverForekomst {
            forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsTilleggIInntekt -
                forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsFradragIInntekt
        }
    }
