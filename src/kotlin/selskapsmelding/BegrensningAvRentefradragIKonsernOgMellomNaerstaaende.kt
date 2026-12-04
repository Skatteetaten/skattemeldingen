@file:Suppress("ClassName")

package no.skatteetaten.fastsetting.formueinntekt.skattemelding.selskapsmelding.sdf.beregning.kalkyler

import java.math.BigDecimal
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.beregningdsl.dsl.util.medAntallDesimaler
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.beregningdsl.dsl.util.somHeltall
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.beregningdsl.dsl.v2.beregner.HarKalkylesamling
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.beregningdsl.dsl.v2.beregner.Kalkylesamling
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.beregningdsl.dsl.v2.kalkyle.kalkyle
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.mapping.util.Sats
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.selskapsmelding.sdf.Deltakerrolle
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.selskapsmelding.sdf.beregning.erNokus
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.selskapsmelding.sdf.beregning.erSdf
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.selskapsmelding.sdf.beregning.kalkyler.rederi.RederiUtil
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.selskapsmelding.sdf.beregning.kalkyler.rederi.RederiUtil.skalBeregneRederi
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.selskapsmelding.sdf.modell
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.selskapsmelding.sdf.modellV3

private const val UNNTAKSREGEL_PAA_SELSKAPSNIVAA = "unntaksregelPaaSelskapsnivaa"
private const val UNNTAKSREGEL_PAA_NASJONALTNIVAA = "unntaksregelPaaNasjonaltNivaa"

object BegrensningAvRentefradragIKonsernOgMellomNaerstaaende : HarKalkylesamling {

    val samletRentekostnadOgGarantiprovisjonKalkyle = kalkyle("samletRentekostnadOgGarantiprovisjon") {
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            val samletRentekostnadOgGarantiprovisjon =
                forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_totalRentekostnad +
                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_garantiprovisjonForGjeld

            hvis(
                forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletGjeldVedInngangenTilInntektsaaret.harVerdi()
                    || forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletGjeldVedUtgangenAvInntektsaaret.harVerdi()
                    || forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletGjeldTilNaerstaaendeVedInngangenTilInntektsaaret.harVerdi()
                    || forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletGjeldTilNaerstaaendeVedUtgangenAvInntektsaaret.harVerdi()
            ) {
                settFelt(forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletRentekostnadOgGarantiprovisjon) {
                    samletRentekostnadOgGarantiprovisjon
                }
            }

            hvis(
                forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletGjeldVedInngangenTilInntektsaaret.harVerdi()
                    || forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletGjeldVedUtgangenAvInntektsaaret.harVerdi()
                    || forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletGjeldTilNaerstaaendeVedInngangenTilInntektsaaret.harVerdi()
                    || forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletGjeldTilNaerstaaendeVedUtgangenAvInntektsaaret.harVerdi()
            ) {
                settFelt(forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletRentekostnadOgGarantiprovisjon) {
                    samletRentekostnadOgGarantiprovisjon
                }
            }
        }
    }

    val andelAvRentekostnadSelskapMvISammeKonsernKalkyle = kalkyle("andelAvRentekostnadSelskapMvISammeKonsern") {
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            val samletGjeldTilNaerstaaende =
                forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletGjeldTilNaerstaaendeVedInngangenTilInntektsaaret +
                    forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletGjeldTilNaerstaaendeVedUtgangenAvInntektsaaret
            val samletGjeld =
                forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletGjeldVedInngangenTilInntektsaaret +
                    forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletGjeldVedUtgangenAvInntektsaaret
            val rentekostnad = forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletRentekostnadOgGarantiprovisjon
            hvis(samletGjeldTilNaerstaaende.harVerdi() && samletGjeld.erPositiv() && rentekostnad.harVerdi()) {
                settFelt(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_andelAvRentekostnad) {
                    ((samletGjeldTilNaerstaaende / samletGjeld) * rentekostnad).somHeltall()
                }
            }
        }
    }

    val andelAvRentekostnadAnnenNaerstaaendePartKalkyle = kalkyle("andelAvRentekostnadAnnenNaerstaaendePart") {
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            val samletGjeldTilNaerstaaende =
                forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletGjeldTilNaerstaaendeVedInngangenTilInntektsaaret +
                    forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletGjeldTilNaerstaaendeVedUtgangenAvInntektsaaret
            val samletGjeld =
                forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletGjeldVedInngangenTilInntektsaaret +
                    forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletGjeldVedUtgangenAvInntektsaaret
            val rentekostnad = forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletRentekostnadOgGarantiprovisjon
            hvis(samletGjeldTilNaerstaaende.harVerdi() && samletGjeld.erPositiv() && rentekostnad.harVerdi()) {
                settFelt(forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_andelAvRentekostnad) {
                    ((samletGjeldTilNaerstaaende / samletGjeld) * rentekostnad).somHeltall()
                }
            }
        }
    }

    val nettoRentekostnadKalkyle = kalkyle("nettoRentekostnad") {
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            settFelt(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_nettoRentekostnad) {
                forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_totalRentekostnad +
                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_garantiprovisjonForGjeld -
                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_totalRenteinntekt -
                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_gevinstVedRealisasjonAvOverEllerUnderkursobligasjon +
                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_tapVedRealisasjonAvOverEllerUnderkursobligasjon -
                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_gevinstVedRealisasjonAvSammensattMengdegjeldsbrevEllerFordringSomIkkeSkalDekomponeres +
                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_tapVedRealisasjonAvSammensattMengdegjeldsbrevEllerFordringSomIkkeSkalDekomponeres
            }
        }
    }

    val totalRentekostnadBetaltTilSelskapMvISammeKonsernKalkyle = kalkyle("totalRentekostnadBetaltTilSelskapMvISammeKonsern") {
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            settFelt(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalRentekostnadBetaltTilSelskapMvISammeKonsern) {
                val rentekostnaderTransaksjonerTilEllerFraNaerstaaendeMv =
                    forekomsterAv(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_transaksjonTilEllerFraNaerstaaendeMv) summerVerdiFraHverForekomst {
                        forekomstType.rentekostnadBetaltTilSelskapMvISammeKonsern.tall()
                    }
                val rentekostnaderNaerstaaendeSomGarantist =
                    forekomsterAv(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_rentekostnadMedNaerstaaendeSomGarantist) summerVerdiFraHverForekomst {
                        forekomstType.rentekostnadBetaltTilSelskapMvISammeKonsern.tall()
                    }
                val rentekostnaderNaerstaaendeSomFordringshaver =
                    forekomsterAv(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_rentekostnadMedNaerstaaendeSomFordringshaver) summerVerdiFraHverForekomst {
                        forekomstType.rentekostnadBetaltTilSelskapMvISammeKonsern.tall()
                    }
                rentekostnaderTransaksjonerTilEllerFraNaerstaaendeMv +
                    rentekostnaderNaerstaaendeSomGarantist +
                    rentekostnaderNaerstaaendeSomFordringshaver +
                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_rentekostnadTilGarantiprovisjonForGjeldTilSelskapMvISammeKonsern +
                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_andelAvRentekostnad
            }
        }
    }

    val totalRenteinntektMottattFraSelskapMvISammeKonsernKalkyle = kalkyle("totalRenteinntektMottattFraSelskapMvISammeKonsern") {
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            settFelt(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalRenteinntektMottattFraSelskapMvISammeKonsern) {
                val renteinntekterTransaksjonerTilEllerFraNaerstaaendeMv =
                    forekomsterAv(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_transaksjonTilEllerFraNaerstaaendeMv) summerVerdiFraHverForekomst {
                        forekomstType.renteinntektMottattFraSelskapMvISammeKonsern.tall()
                    }
                renteinntekterTransaksjonerTilEllerFraNaerstaaendeMv -
                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_tapVedRealisasjonAvOverEllerUnderkursobligasjonTilSelskapMvISammeKonsern +
                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_gevinstVedRealisasjonAvOverEllerUnderkursobligasjonTilSelskapMvISammeKonsern -
                    forekomstType.tapVedRealisasjonAvSammensattMengdegjeldsbrevEllerFordringSomIkkeSkalDekomponeresTilSelskapMvISammeKonsern +
                    forekomstType.gevinstVedRealisasjonAvSammensattMengdegjeldsbrevEllerFordringSomIkkeSkalDekomponeresTilSelskapMvISammeKonsern
            }
        }
    }

    val totalRentekostnadBetaltTilAnnenNaerstaaendePartKalkyle = kalkyle("totalRentekostnadBetaltTilAnnenNaerstaaendePart") {
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            settFelt(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalRentekostnadBetaltTilAnnenNaerstaaendePart) {
                val rentekostnaderTransaksjonerTilEllerFraNaerstaaendeMv =
                    forekomsterAv(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_transaksjonTilEllerFraNaerstaaendeMv) summerVerdiFraHverForekomst {
                        forekomstType.rentekostnadBetaltTilAnnenNaerstaaendePart.tall()
                    }
                val rentekostnaderNaerstaaendeSomGarantist =
                    forekomsterAv(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_rentekostnadMedNaerstaaendeSomGarantist) summerVerdiFraHverForekomst {
                        forekomstType.rentekostnadBetaltTilAnnenNaerstaaendePart.tall()
                    }
                val rentekostnaderNaerstaaendeSomFordringshaver =
                    forekomsterAv(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_rentekostnadMedNaerstaaendeSomFordringshaver) summerVerdiFraHverForekomst {
                        forekomstType.rentekostnadBetaltTilAnnenNaerstaaendePart.tall()
                    }
                rentekostnaderTransaksjonerTilEllerFraNaerstaaendeMv +
                    rentekostnaderNaerstaaendeSomGarantist +
                    rentekostnaderNaerstaaendeSomFordringshaver +
                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_rentekostnadTilGarantiprovisjonForGjeldTilAnnenNaerstaaendePart +
                    forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_andelAvRentekostnad
            }
        }
    }

    val totalRenteinntektMottattFraAnnenNaerstaaendePartKalkyle = kalkyle("totalRenteinntektMottattFraAnnenNaerstaaendePart") {
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            settFelt(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalRenteinntektMottattFraAnnenNaerstaaendePart) {
                val renteinntekterTransaksjonerTilEllerFraNaerstaaendeMv =
                    forekomsterAv(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_transaksjonTilEllerFraNaerstaaendeMv) summerVerdiFraHverForekomst {
                        forekomstType.renteinntektMottattFraAnnenNaerstaaendePart.tall()
                    }
                renteinntekterTransaksjonerTilEllerFraNaerstaaendeMv -
                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_tapVedRealisasjonAvOverEllerUnderkursobligasjonTilAnnenNaerstaaendePart +
                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_gevinstVedRealisasjonAvOverEllerUnderkursobligasjonTilAnnenNaerstaaendePart -
                    forekomstType.tapVedRealisasjonAvSammensattMengdegjeldsbrevEllerFordringSomIkkeSkalDekomponeresTilAnnenNaerstaaendePart +
                    forekomstType.gevinstVedRealisasjonAvSammensattMengdegjeldsbrevEllerFordringSomIkkeSkalDekomponeresTilAnnenNaerstaaendePart
            }
        }
    }

    val totalNettoRentekostnadTilSelskapISammeKonsernKalkyle = kalkyle("totalNettoRentekostnadTilSelskapISammeKonsern") {
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            settFelt(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalNettoRentekostnadTilSelskapISammeKonsern) {
                forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalRentekostnadBetaltTilSelskapMvISammeKonsern -
                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalRenteinntektMottattFraSelskapMvISammeKonsern
            }
        }
    }

    val nettoRentekostnadTilAnnenNaerstaaendePartUtenforKonsernKalkyle = kalkyle("nettoRentekostnadTilAnnenNaerstaaendePartUtenforKonsern") {
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            settFelt(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_nettoRentekostnadTilAnnenNaerstaaendePartUtenforKonsern) {
                forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalRentekostnadBetaltTilAnnenNaerstaaendePart -
                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalRenteinntektMottattFraAnnenNaerstaaendePart
            }
        }
    }

    val totalNettoRentekostnadTilNaerstaaendeMvKalkyle = kalkyle("totalNettoRentekostnadTilNaerstaaendeMv") {
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            settFelt(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalNettoRentekostnaderTilNaerstaaendeMv) {
                forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalNettoRentekostnadTilSelskapISammeKonsern +
                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_nettoRentekostnadTilAnnenNaerstaaendePartUtenforKonsern
            }
        }
    }

    val grunnlagForRentefradragsrammeKalkyle = kalkyle("grunnlagForRentefradragsramme") {
        val erSdf = erSdf()
        val erNokus = erNokus()

        val naeringsinntekt = modell.inntektOgUnderskudd.naeringsinntekt.tall()
        val underskudd = modell.inntektOgUnderskudd.underskudd.tall()
        val samletFinansinntekt = modell.rederiskatteordning_finansinntektOgFinansunderskudd.samletFinansinntekt.tall()
        val samletFinansunderskudd = modell.rederiskatteordning_finansinntektOgFinansunderskudd.samletFinansunderskudd.tall()
        val inntektForSelskapMedPersonligDeltakerINokus = modell.inntektOgUnderskudd.inntektOgUnderskuddForSelskapMedPersonligDeltakerINokus_naeringsinntekt.tall()
        val underskuddForSelskapMedPersonligDeltakerINokus = modell.inntektOgUnderskudd.inntektOgUnderskuddForSelskapMedPersonligDeltakerINokus_underskudd.tall()

        forekomsterAv(modell.rentebegrensningFastland) der {
            erSdf || (erNokus && forekomstType.deltakerrolle ulik Deltakerrolle.ordinaerDeltaker)
        } forHverForekomst {
            val inntektEllerUnderskudd = if (erNokus && forekomstType.deltakerrolle lik Deltakerrolle.personligDeltakerINokus) {
                inntektForSelskapMedPersonligDeltakerINokus - underskuddForSelskapMedPersonligDeltakerINokus
            } else if (forekomstType.deltakerrolle lik Deltakerrolle.deltakerErRederi) {
                samletFinansinntekt - samletFinansunderskudd
            } else {
                naeringsinntekt - underskudd
            }
            val tilleggForSkattemessigAvskrivning = if (forekomstType.deltakerrolle lik Deltakerrolle.deltakerErRederi) {
                null
            } else {
                forekomstType.beregningsgrunnlagForRentefradragsramme_tilleggForSkattemessigAvskrivning.tall()
            }
            settFelt(forekomstType.beregningsgrunnlagForRentefradragsramme_grunnlagForRentefradragsramme) {
                inntektEllerUnderskudd +
                    tilleggForSkattemessigAvskrivning -
                    forekomstType.beregningsgrunnlagForRentefradragsramme_periodisertLeiekostnad -
                    forekomstType.beregningsgrunnlagForRentefradragsramme_direkteInntektsfoertVederlagForAvskrevetAnleggsmiddel +
                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_nettoRentekostnad
            }
        }
    }

    val nettoRentekostnadBeregningsgrunnlagTilleggEllerFradragIInntektKalkyle =
        kalkyle("nettoRentekostnadBeregningsgrunnlagTilleggEllerFradragIInntekt") {
            val inntektsaar = inntektsaar
            forAlleForekomsterAv(modell.rentebegrensningFastland) {

                settFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_nettoRentekostnad) {
                    if (inntektsaar.gjeldendeInntektsaar <= 2024 &&
                        forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_nettoRentekostnad.harIkkeVerdi() &&
                        forekomstType.erKonsernIhtRegelverkForRentebegrensning.harVerdi()
                    ) {
                        BigDecimal.ZERO
                    } else {
                        forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_nettoRentekostnad.tall() medMinimumsverdi 0
                    }
                }
            }
        }

    val rentefradragsrammeKalkyle = kalkyle("rentefradragsramme") {
        val satser = satser!!
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            hvis(forekomstType.beregningsgrunnlagForRentefradragsramme_grunnlagForRentefradragsramme.erPositiv()) {
                settFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_rentefradragsramme) {
                    (forekomstType.beregningsgrunnlagForRentefradragsramme_grunnlagForRentefradragsramme * satser.sats(
                        Sats.rentebegrensning_fradragsrammeProsent
                    )).somHeltall()
                }
            }
            hvis(
                forekomstType.beregningsgrunnlagForRentefradragsramme_grunnlagForRentefradragsramme.erNegativ() ||
                    forekomstType.beregningsgrunnlagForRentefradragsramme_grunnlagForRentefradragsramme lik 0
            ) {
                settFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_rentefradragsramme) {
                    BigDecimal.ZERO
                }
            }
        }
    }

    val differanseMellomNettoRentekostnadOgRentefradragsrammenKalkyle = kalkyle("differanseMellomNettoRentekostnadOgRentefradragsrammen") {
        val inntektsaar = inntektsaar
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            hvis(
                inntektsaar.gjeldendeInntektsaar < 2025
                    || forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_nettoRentekostnad.harVerdi()
            ) {
                settFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_differanseMellomNettoRentekostnadOgRentefradragsrammen) {
                    forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_nettoRentekostnad -
                        forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_rentefradragsramme
                }
            }
        }
    }

    val tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsrammenKalkyle =
        kalkyle("tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsrammenKalkyle") {
            val inntektsaar = inntektsaar
            forAlleForekomsterAv(modell.rentebegrensningFastland) {
                hvis(forekomstType.erKonsernIhtRegelverkForRentebegrensning.erUsann()) {
                    settFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme) {
                        if (forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_nettoRentekostnad mindreEllerLik this@kalkyle.satser!!.sats(
                                Sats.rentebegrensning_grensebeloepUtenforKonsern
                            )
                        ) {
                            BigDecimal.ZERO
                        } else {
                            if (inntektsaar.gjeldendeInntektsaar <= 2025) {
                                lavesteTallAv(
                                    forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_differanseMellomNettoRentekostnadOgRentefradragsrammen.tall(),
                                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_nettoRentekostnadTilAnnenNaerstaaendePartUtenforKonsern.tall()
                                ) medMinimumsverdi 0
                            } else {
                                lavesteTallAv(
                                    forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_differanseMellomNettoRentekostnadOgRentefradragsrammen.tall(),
                                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalNettoRentekostnaderTilNaerstaaendeMv.tall()
                                ) medMinimumsverdi 0
                            }
                        }
                    }
                }
                hvis(forekomstType.erKonsernIhtRegelverkForRentebegrensning.erSann()) {
                    settFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme) {
                        if (
                            forekomstType.harRentekostnadLavereEnnTerskelbeloepPerNorskDelAvKonsern.erSann() &&
                            ((forekomstType.annetForetakRapportererPaaVegneAvKonsern.erSann() && forekomstType.annetForetakSomRapportererPaaVegneAvKonsern_identifikator.harVerdi()) ||
                                (forekomstType.annetForetakRapportererPaaVegneAvKonsern.erUsann() &&
                                    !generiskModell.verdiFor(forekomstType.annetSelskapIKonsern.selskapetsOrganisasjonsnummer)
                                        .isNullOrBlank() &&
                                    !generiskModell.verdiFor(forekomstType.annetSelskapIKonsern.nettoFradragsfoertRentekostnad)
                                        .isNullOrBlank()))
                        ) {
                            BigDecimal.ZERO
                        } else {
                            lavesteTallAv(
                                forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_nettoRentekostnad.tall(),
                                forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_differanseMellomNettoRentekostnadOgRentefradragsrammen.tall()
                            ) medMinimumsverdi 0
                        }
                    }
                }
            }
        }

    val tilbakefoertTilleggIInntektForSelskapIKonsernMvKalkyle =
        kalkyle("tilbakefoertTilleggIInntektForSelskapIKonsernMv") {
            val harUnntakForRentebegrensningSkalBekreftesAvRevisor =
                modell.unntakForRentebegrensningFastland.unntakForRentebegrensningSkalBekreftesAvRevisor.erSann()
            val harUnntaksregelPaaSelskapsnivaa =
                modell.unntakForRentebegrensningFastland.anvendtUnntaksregel_unntaksregeltype.verdi() == UNNTAKSREGEL_PAA_SELSKAPSNIVAA
            val harUnntaksregelPaaNasjonaltNivaa =
                modell.unntakForRentebegrensningFastland.anvendtUnntaksregel_unntaksregeltype.verdi() == UNNTAKSREGEL_PAA_NASJONALTNIVAA
            val harEgenkapitalVedUtgangenAvRegnskapsaaretFoerInntektsaaret =
                modell.unntakForRentebegrensningFastland.opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_egenkapitalVedUtgangenAvRegnskapsaaretFoerInntektsaaret.harVerdi()
            val balansesumVedUtgangenAvRegnskapsaaretFoerInntektsaaret =
                modell.unntakForRentebegrensningFastland.opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_balansesumVedUtgangenAvRegnskapsaaretFoerInntektsaaret.harVerdi()
            val harPositivEllerNegativEgenkapitalIKonsernregnskapGlobalt = (
                modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_positivEgenkapitalIKonsernregnskapGlobalt.harVerdi()
                    || modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_negativEgenkapitalIKonsernregnskapGlobalt.harVerdi()
                )
            val harBalansesumIKonsernregnskapGlobalt =
                modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_balansesumIKonsernregnskapGlobalt.harVerdi()
            val erHelnorskKonsern = modell.unntakForRentebegrensningFastland.anvendtUnntaksregel_erHelnorskKonsern.erSann()
            val harSelskapetErInkludertIAnnenInnrapportering = modell.unntakForRentebegrensningFastland.anvendtUnntaksregel_selskapetErInkludertIAnnenInnrapportering.erSann()
            val harIdentifikator = modell.unntakForRentebegrensningFastland.anvendtUnntaksregel_annetSelskapSomRapportererPaaVegneAvKonsern_identifikator.harVerdi()
            val harBalansesumVedUtgangenAvRegnskapsaaretFoerInntektsaaret = modell.unntakForRentebegrensningFastland.opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_balansesumVedUtgangenAvRegnskapsaaretFoerInntektsaaret.harVerdi()
            val egenkapitalandelForSelskapetEllerNorskDelAvKonsernetSoerst =
                (modell.unntakForRentebegrensningFastland.opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_egenkapitalandelForSelskapetEllerNorskDelAvKonsernet + 2) stoerreEllerLik modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_egenkapitalandelIKonsernregnskap
            val harAnnetSelskapINorskDelAvEllerInnenlandskKonsernSelskapetsOrganisasjonsnummer = finnForekomsterMed(modell.unntakForRentebegrensningFastland.anvendtUnntaksregel_annetSelskapINorskDelAvEllerInnenlandskKonsern) {
                forekomstType.selskapetsOrganisasjonsnummer.harVerdi()
            }.isNotEmpty()

            forAlleForekomsterAv(modell.rentebegrensningFastland) {
                hvis(
                    forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme.erPositiv()
                        && forekomstType.erKonsernIhtRegelverkForRentebegrensning.erSann()
                        && harUnntakForRentebegrensningSkalBekreftesAvRevisor
                        && harUnntaksregelPaaSelskapsnivaa
                        && harEgenkapitalVedUtgangenAvRegnskapsaaretFoerInntektsaaret
                        && balansesumVedUtgangenAvRegnskapsaaretFoerInntektsaaret
                        && harPositivEllerNegativEgenkapitalIKonsernregnskapGlobalt
                        && harBalansesumIKonsernregnskapGlobalt
                        && egenkapitalandelForSelskapetEllerNorskDelAvKonsernetSoerst
                ) {
                    settFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilbakefoertTilleggIInntektForSelskapIKonsernMv) {
                        forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme.tall().somHeltall()
                    }
                }
                hvis(
                    forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme.erPositiv()
                        && forekomstType.erKonsernIhtRegelverkForRentebegrensning.erSann()
                        && harUnntakForRentebegrensningSkalBekreftesAvRevisor
                        && harUnntaksregelPaaNasjonaltNivaa
                ) {
                    hvis(
                        erHelnorskKonsern
                            && !harSelskapetErInkludertIAnnenInnrapportering
                            && harAnnetSelskapINorskDelAvEllerInnenlandskKonsernSelskapetsOrganisasjonsnummer
                    ) {
                        settFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilbakefoertTilleggIInntektForSelskapIKonsernMv) {
                            forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme.tall().somHeltall()
                        }
                    }
                    hvis(
                        harSelskapetErInkludertIAnnenInnrapportering
                            && harIdentifikator
                    ) {
                        settFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilbakefoertTilleggIInntektForSelskapIKonsernMv) {
                            forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme.tall().somHeltall()
                        }
                    }
                    hvis(
                        !erHelnorskKonsern
                            && !harSelskapetErInkludertIAnnenInnrapportering
                            && harAnnetSelskapINorskDelAvEllerInnenlandskKonsernSelskapetsOrganisasjonsnummer
                            && harEgenkapitalVedUtgangenAvRegnskapsaaretFoerInntektsaaret
                            && harBalansesumVedUtgangenAvRegnskapsaaretFoerInntektsaaret
                            && harPositivEllerNegativEgenkapitalIKonsernregnskapGlobalt
                            && harBalansesumIKonsernregnskapGlobalt
                            && egenkapitalandelForSelskapetEllerNorskDelAvKonsernetSoerst
                    ) {
                        settFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilbakefoertTilleggIInntektForSelskapIKonsernMv) {
                            forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme.tall().somHeltall()
                        }
                    }
                }
            }
        }

    val korrigertRentestoerrelse = kalkyle("korrigertRentestoerrelse") {
        val inntektsaar = inntektsaar
        var harUnntaksregel = modell.unntakForRentebegrensningFastland.anvendtUnntaksregel_unntaksregeltype.harVerdi()
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            val skalSetteFelt2024 = inntektsaar.gjeldendeInntektsaar <= 2024 &&
                forekomstType.erKonsernIhtRegelverkForRentebegrensning.erSann() &&
                (forekomstType.harRentekostnadLavereEnnTerskelbeloepPerNorskDelAvKonsern.erSann() &&
                    (forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme.harIkkeVerdi() ||
                        forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme lik 0)) ||
                (harUnntaksregel &&
                    (forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilbakefoertTilleggIInntektForSelskapIKonsernMv.harVerdi() ||
                        forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme lik 0)
                    )
            val skalSetteFelt2025 = inntektsaar.gjeldendeInntektsaar >= 2025 &&
                forekomstType.erKonsernIhtRegelverkForRentebegrensning.erSann()

            hvis(skalSetteFelt2024 || skalSetteFelt2025) {
                var verdi =
                    modell.rentebegrensningFastland.grunnlagForBeregningAvSelskapetsNettoRentekostnad_nettoRentekostnad.tall()
                val totalNettoRentekostnadTilSelskapISammeKonsern =
                    modell.rentebegrensningFastland.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalNettoRentekostnadTilSelskapISammeKonsern.tall()

                if (totalNettoRentekostnadTilSelskapISammeKonsern.erNegativ()) {
                    verdi -= totalNettoRentekostnadTilSelskapISammeKonsern
                }
                hvis(verdi.erPositiv()) {
                    settFelt(modell.rentebegrensningFastland.beregningsgrunnlagTilleggEllerFradragIInntekt_korrigertRentestoerrelse) {
                        verdi
                    }
                }
            }
        }
    }

    val tilleggIInntektForSelskapIKonsernMvSomFaarAvskaaretFradragForRenterTilAndreNaerstaaendeKalkyle =
        kalkyle("tilleggIInntektForSelskapIKonsernMvSomFaarAvskaaretFradragForRenterTilAndreNaerstaaende") {
            val inntektsaar = inntektsaar
            val satser = satser!!
            forAlleForekomsterAv(modell.rentebegrensningFastland) {
                val skalSetteFelt2024 = inntektsaar.gjeldendeInntektsaar <= 2024
                    && forekomstType.erKonsernIhtRegelverkForRentebegrensning.erSann()
                    && forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_korrigertRentestoerrelse.harVerdi()
                    && forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_korrigertRentestoerrelse stoerreEnn satser.sats(
                    Sats.rentebegrensning_grensebeloepUtenforKonsern
                )
                    && forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_korrigertRentestoerrelse stoerreEnn forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_rentefradragsramme
                    && forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_nettoRentekostnadTilAnnenNaerstaaendePartUtenforKonsern.erPositiv()

                hvis(skalSetteFelt2024) {
                    settFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektForSelskapIKonsernMvSomFaarAvskaaretFradragForRenterTilAndreNaerstaaende) {
                        lavesteTallAv(
                            forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_nettoRentekostnadTilAnnenNaerstaaendePartUtenforKonsern.tall(),
                            (forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_korrigertRentestoerrelse - forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_rentefradragsramme)
                        )
                    }
                }

                val skalSetteFelt2025 = inntektsaar.gjeldendeInntektsaar >= 2025
                    && forekomstType.erKonsernIhtRegelverkForRentebegrensning.erSann()
                    && forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_korrigertRentestoerrelse.harVerdi()
                    && forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_korrigertRentestoerrelse stoerreEnn satser.sats(
                    Sats.rentebegrensning_grensebeloepUtenforKonsern
                )
                    && ((forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme.harIkkeVerdi()
                    || forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme lik 0)
                    || (forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme.harVerdi()
                    && forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme lik
                    forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilbakefoertTilleggIInntektForSelskapIKonsernMv.verdi()
                ))

                hvis(skalSetteFelt2025) {
                    settFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektForSelskapIKonsernMvSomFaarAvskaaretFradragForRenterTilAndreNaerstaaende) {
                        (lavesteTallAv(
                            forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_nettoRentekostnadTilAnnenNaerstaaendePartUtenforKonsern.tall(),
                            (forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_korrigertRentestoerrelse - forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_rentefradragsramme)
                        ) medMinimumsverdi 0) ?: BigDecimal.ZERO
                    }
                }
            }
        }

    val aaretsTilleggIInntektKalkyle = kalkyle("aaretsTilleggIInntekt") {
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            settFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsTilleggIInntekt) {
                (forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme -
                    forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilbakefoertTilleggIInntektForSelskapIKonsernMv +
                    forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektForSelskapIKonsernMvSomFaarAvskaaretFradragForRenterTilAndreNaerstaaende) medMinimumsverdi 0
            }
        }
    }

    val aaretsFradragIInntektKalkyle = kalkyle("aaretsFradragIInntekt") {
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            hvis(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_differanseMellomNettoRentekostnadOgRentefradragsrammen mindreEllerLik 0 &&
                (forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsTilleggIInntekt lik 0 ||
                    forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsTilleggIInntekt.harIkkeVerdi())) {
                val sumFremfoertRentefradragFraTidligereAar =
                    forekomsterAv(forekomstType.rentefradragTilFremfoeringTidligereAar) summerVerdiFraHverForekomst {
                        forekomstType.fremfoertRentefradragFraTidligereAar.tall()
                    }
                hvis(sumFremfoertRentefradragFraTidligereAar.erPositiv()) {
                    settFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsFradragIInntekt) {
                        lavesteTallAv(
                            forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_differanseMellomNettoRentekostnadOgRentefradragsrammen.tall()
                                .absoluttverdi(),
                            sumFremfoertRentefradragFraTidligereAar
                        )
                    }
                }
            }
        }
    }

    val tilleggEllerFradragIInntektSomFoelgeAvRentebegrensningKalkyle = kalkyle("tilleggIInntektSomFoelgeAvRentebegrensning") {
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            val tilleggEllerFradragIInntektSomFoelgeAvRentebegrensning =
                forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsTilleggIInntekt -
                    forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsFradragIInntekt
            if (tilleggEllerFradragIInntektSomFoelgeAvRentebegrensning.erPositiv()) {
                settFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvRentebegrensning) {
                    tilleggEllerFradragIInntektSomFoelgeAvRentebegrensning
                }
            } else {
                settFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_fradragIInntektSomFoelgeAvRentebegrensning) {
                    tilleggEllerFradragIInntektSomFoelgeAvRentebegrensning.absoluttverdi()
                }
            }
        }
    }

    val fremfoertRentefradragFraTidligereAarInnenforAaretsTillatteRentefradragKalkyle = kalkyle("fremfoertRentefradragFraTidligereAarInnenforAaretsTillatteRentefradrag") {
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            val sumFremfoertRentefradragFraTidligereAar =
                forekomsterAv(forekomstType.rentefradragTilFremfoeringTidligereAar) summerVerdiFraHverForekomst {
                    forekomstType.fremfoertRentefradragFraTidligereAar.tall()
                }
            hvis(sumFremfoertRentefradragFraTidligereAar.erPositiv() && forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_nettoRentekostnad stoerreEllerLik 0) {
                val nettoRentekostnad = (forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_nettoRentekostnad -
                    forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvRentebegrensning +
                    forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_fradragIInntektSomFoelgeAvRentebegrensning) medMinimumsverdi 0
                settFelt(forekomstType.rentefradragTilFremfoeringIInntektsaaret_fremfoertRentefradragFraTidligereAarInnenforAaretsTillatteRentefradrag) {
                    lavesteTallAv(sumFremfoertRentefradragFraTidligereAar, nettoRentekostnad)
                }
            }
        }
    }

    val justeringForSdfEllerNokusKalkyle = kalkyle("justeringForSdfEllerNokus") {
        hvis(erSdf() || erNokus()) {
            var underskudd = modell.inntektOgUnderskudd.underskudd.tall()
            hvis(skalBeregneRederi(RederiUtil.beskatningsordning.verdi())) {
                underskudd =
                    modell.rederiskatteordning_finansinntektOgFinansunderskudd.samletFinansunderskudd.tall()
            }
            var erNokus = erNokus()
            var underskuddINokus = modell.inntektOgUnderskudd.inntektOgUnderskuddForSelskapMedPersonligDeltakerINokus_underskudd.tall()


            val satser = satser!!
            forAlleForekomsterAv(modell.rentebegrensningFastland) {
                hvis(erNokus && (forekomstType.deltakerrolle lik Deltakerrolle.personligDeltakerINokus || forekomstType.deltakerrolle lik Deltakerrolle.annenDeltakerINokus)) {
                    underskudd = underskuddINokus
                }
                val inntektEllerUnderskudd =
                    forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsTilleggIInntekt -
                        underskudd


                var justertVerdiForSdfEllerNokus =
                    (inntektEllerUnderskudd * satser.sats(Sats.rentebegrensning_underskuddSdfOgNokusProsent)).somHeltall()
                        .absoluttverdi()
                if (justertVerdiForSdfEllerNokus stoerreEnn forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsTilleggIInntekt) {
                    justertVerdiForSdfEllerNokus =
                        forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsTilleggIInntekt.tall()
                }
                hvis(inntektEllerUnderskudd.erNegativ()) {
                    settFelt(forekomstType.rentefradragTilFremfoeringIInntektsaaret_justeringForSdfEllerNokus) {
                        justertVerdiForSdfEllerNokus
                    }
                }
            }
        }
    }

    val fremfoerbartRentefradragIInntektIInntektsaaret = kalkyle("fremfoerbartRentefradragIInntektIInntektsaaret") {
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            settFelt(forekomstType.rentefradragTilFremfoeringIInntektsaaret_fremfoerbartRentefradragIInntekt) {
                (forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsTilleggIInntekt +
                    forekomstType.rentefradragTilFremfoeringIInntektsaaret_fremfoertRentefradragFraTidligereAarInnenforAaretsTillatteRentefradrag -
                    forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsFradragIInntekt -
                    forekomstType.rentefradragTilFremfoeringIInntektsaaret_justeringForSdfEllerNokus) medMinimumsverdi 0
            }
        }
    }

    val aaretsAnvendelseAvFremfoertRentefradragFraTidligereAarKalkyle = kalkyle("aaretsAnvendelseAvFremfoertRentefradragFraTidligereAar") {
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            var resterendeFremfoertRentefradrag =
                forekomstType.rentefradragTilFremfoeringIInntektsaaret_fremfoertRentefradragFraTidligereAarInnenforAaretsTillatteRentefradrag.tall()
            forekomsterAv(forekomstType.rentefradragTilFremfoeringTidligereAar) transformerListe { liste ->
                liste.sortedBy { it.generiskModell.verdiFor(it.forekomstType.inntektsaar) }
            } forHverForekomst {
                hvis(resterendeFremfoertRentefradrag.erPositiv()) {
                    val aaretsAnvendelseAvFremfoertRentefradragFraTidligereAar =
                        forekomstType.fremfoertRentefradragFraTidligereAar.tall() medMaksimumsverdi resterendeFremfoertRentefradrag
                    settFelt(forekomstType.aaretsAnvendelseAvFremfoertRentefradragFraTidligereAar) {
                        aaretsAnvendelseAvFremfoertRentefradragFraTidligereAar
                    }
                    resterendeFremfoertRentefradrag -= aaretsAnvendelseAvFremfoertRentefradragFraTidligereAar
                }
            }
        }
    }

    val fremfoerbartRentefradragIInntektTidligereAar = kalkyle("fremfoerbartRentefradragIInntektTidligereAar") {
        forAlleForekomsterAv(modell.rentebegrensningFastland.rentefradragTilFremfoeringTidligereAar) {
            if (forekomstType.inntektsaar lik (this@kalkyle.inntektsaar.gjeldendeInntektsaar - 10)) {
                settFelt(forekomstType.fremfoerbartRentefradragIInntekt) {
                    BigDecimal.ZERO
                }
            } else {
                settFelt(forekomstType.fremfoerbartRentefradragIInntekt) {
                    forekomstType.fremfoertRentefradragFraTidligereAar -
                        forekomstType.aaretsAnvendelseAvFremfoertRentefradragFraTidligereAar
                }
            }
        }
    }
    val fremfoerbarRentekostnadKalkyle = kalkyle("fremfoerbarRentekostnad") {
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            val sumFremfoerbarRentefradragIInntekt =
                forekomsterAv(forekomstType.rentefradragTilFremfoeringTidligereAar) summerVerdiFraHverForekomst {
                    forekomstType.fremfoerbartRentefradragIInntekt.tall()
                }
            settFelt(forekomstType.fremfoerbarRentekostnad) {
                sumFremfoerbarRentefradragIInntekt + forekomstType.rentefradragTilFremfoeringIInntektsaaret_fremfoerbartRentefradragIInntekt
            }
        }
    }

    val samletMottattKonsernbidrag = kalkyle("samletMottattKonsernbidrag") {
        forAlleForekomsterAv(modell.rentebegrensningFastland) {
            settFelt(forekomstType.beregningsgrunnlagForRentefradragsramme_samletMottattKonsernbidrag) {
                forekomsterAv(forekomstType.beregningsgrunnlagForRentefradragsramme_konsernbidragPerMotpart) summerVerdiFraHverForekomst {
                    forekomstType.mottattBeloep.tall()
                }
            }
        }
    }

    val sumAndelAvMottattKonsernbidragSomErAvgittTilAnnetSelskap =
        kalkyle("sumAndelAvMottattKonsernbidragSomErAvgittTilAnnetSelskap") {
            if (inntektsaar.tekniskInntektsaar >= 2025) {
                forAlleForekomsterAv(modell.rentebegrensningFastland) {
                    settFelt(forekomstType.beregningsgrunnlagForRentefradragsramme_sumAndelAvMottattKonsernbidragSomErAvgittTilAnnetSelskap) {
                        forekomsterAv(forekomstType.beregningsgrunnlagForRentefradragsramme_konsernbidragPerMotpart.spesifikasjonAvAvgittAndelAvKonsernbidrag) summerVerdiFraHverForekomst {
                            forekomstType.andelAvMottattKonsernbidragSomErAvgittTilAnnetSelskap.tall()
                        }
                    }
                }
            } else {
                forAlleForekomsterAv(modellV3.rentebegrensning) {
                    settFelt(forekomstType.beregningsgrunnlagForRentefradragsramme_sumAndelAvMotattKonsernbidragSomErAvgittTilAnnetSelskap) {
                        forekomsterAv(forekomstType.beregningsgrunnlagForRentefradragsramme_konsernbidragPerMotpart.spesifikasjonAvAvgittAndelAvKonsernbidrag) summerVerdiFraHverForekomst {
                            forekomstType.andelAvMotattKonsernbidragSomErAvgittTilAnnetSelskap.tall()
                        }
                    }
                }
            }
        }

    val fradragForKonsernbidragSomSkalEkskluderes = kalkyle("fradragForKonsernbidragSomSkalEkskluderes") {
        if (inntektsaar.tekniskInntektsaar >= 2025) {
            forAlleForekomsterAv(modell.rentebegrensningFastland) {
                settFelt(forekomstType.beregningsgrunnlagForRentefradragsramme_fradragForKonsernbidragSomSkalEkskluderes) {
                    forekomstType.beregningsgrunnlagForRentefradragsramme_samletMottattKonsernbidrag -
                        forekomstType.beregningsgrunnlagForRentefradragsramme_sumAndelAvMottattKonsernbidragSomErAvgittTilAnnetSelskap
                }
            }
        } else {
            forAlleForekomsterAv(modellV3.rentebegrensning) {
                settFelt(forekomstType.beregningsgrunnlagForRentefradragsramme_fradragForKonsernbidragSomSkalEkskluderes) {
                    forekomstType.beregningsgrunnlagForRentefradragsramme_samletMottattKonsernbidrag -
                        forekomstType.beregningsgrunnlagForRentefradragsramme_sumAndelAvMotattKonsernbidragSomErAvgittTilAnnetSelskap
                }
            }
        }
    }
    
    val egenkapitalandelIKonsernregnskapKalkyle = kalkyle("egenkapitalandelIKonsernregnskap") {
        hvis(modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_positivEgenkapitalIKonsernregnskapGlobalt.erPositiv()) {
            settUniktFelt(modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_egenkapitalandelIKonsernregnskap) {
                if (modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_balansesumIKonsernregnskapGlobalt.erPositiv()) {
                    modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_positivEgenkapitalIKonsernregnskapGlobalt / modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_balansesumIKonsernregnskapGlobalt * 100 medAntallDesimaler 2
                } else {
                    BigDecimal(100)
                }
            }
        }

        hvis(
            modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_positivEgenkapitalIKonsernregnskapGlobalt lik 0 || modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_negativEgenkapitalIKonsernregnskapGlobalt stoerreEllerLik 0
        ) {
            settUniktFelt(modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_egenkapitalandelIKonsernregnskap) {
                BigDecimal.ZERO
            }
        }
    }

    val samletKorrigertEgenkapitalISelskapetEllerNorskDelAvKonsernetKalkyle = kalkyle("samletKorrigertEgenkapitalISelskapetEllerNorskDelAvKonsernet") {
        settUniktFelt(modell.unntakForRentebegrensningFastland.opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_samletKorrigertEgenkapitalISelskapetEllerNorskDelAvKonsernet) {
            (modell.unntakForRentebegrensningFastland.opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_egenkapitalVedUtgangenAvRegnskapsaaretFoerInntektsaaret +
                modell.unntakForRentebegrensningFastland.spesifikasjonAvOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper_samletOekningAvEgenkapital -
                modell.unntakForRentebegrensningFastland.spesifikasjonAvOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper_samletReduksjonAvEgenkapital +
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_samletOekningAvEgenkapital -
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_samletReduksjonAvEgenkapital).somHeltall()
        }
    }

    val samletKorrigertBalansesumISelskapetEllerNorskDelAvKonsernetKalkyle = kalkyle("samletKorrigertBalansesumISelskapetEllerNorskDelAvKonsernet") {
        settUniktFelt(modell.unntakForRentebegrensningFastland.opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_samletKorrigertBalansesumISelskapetEllerNorskDelAvKonsernet) {
            (modell.unntakForRentebegrensningFastland.opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_balansesumVedUtgangenAvRegnskapsaaretFoerInntektsaaret +
                modell.unntakForRentebegrensningFastland.spesifikasjonAvOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper_samletOekningAvBalansesum -
                modell.unntakForRentebegrensningFastland.spesifikasjonAvOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper_samletReduksjonAvBalansesum +
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_samletOekningAvBalansesum -
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_samletReduksjonAvBalansesum).somHeltall()
        }
    }

    val egenkapitalandelForSelskapetEllerNorskDelAvKonsernetKalkyle =
        kalkyle("egenkapitalandelForSelskapetEllerNorskDelAvKonsernet") {
            val samletKorrigertEgenkapital =
                modell.unntakForRentebegrensningFastland
                    .opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_samletKorrigertEgenkapitalISelskapetEllerNorskDelAvKonsernet

            val samletKorrigertBalansesum =
                modell.unntakForRentebegrensningFastland
                    .opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_samletKorrigertBalansesumISelskapetEllerNorskDelAvKonsernet

            val egenkapitalandel =
                modell.unntakForRentebegrensningFastland
                    .opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_egenkapitalandelForSelskapetEllerNorskDelAvKonsernet

            if (inntektsaar.tekniskInntektsaar >= 2026) {
                hvis(samletKorrigertEgenkapital.erPositiv() && samletKorrigertBalansesum.erPositiv()
                ) {
                    settUniktFelt(egenkapitalandel) {
                        (samletKorrigertEgenkapital / samletKorrigertBalansesum) *
                            100 medAntallDesimaler 2
                    }
                }

                hvis(samletKorrigertEgenkapital.erPositiv() &&
                    samletKorrigertBalansesum.harVerdi() &&
                    samletKorrigertBalansesum mindreEllerLik 0
                ) {
                    settUniktFelt(egenkapitalandel) {
                        BigDecimal(100)
                    }
                }

                hvis(samletKorrigertEgenkapital.harVerdi() &&
                    (samletKorrigertEgenkapital mindreEllerLik 0 ||
                        !samletKorrigertBalansesum.harVerdi())
                ) {
                    settUniktFelt(egenkapitalandel) {
                        BigDecimal.ZERO
                    }
                }
            } else {
                hvis(
                    samletKorrigertEgenkapital ulik 0 &&
                        samletKorrigertBalansesum.harVerdi() &&
                        samletKorrigertBalansesum ulik 0
                ) {
                    settUniktFelt(egenkapitalandel) {
                        (samletKorrigertEgenkapital / samletKorrigertBalansesum) *
                            100 medAntallDesimaler 2 medMinimumsverdi 0
                    }
                }
            }
        }

    val samletOekningAvEgenkapitalOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper = kalkyle("samletOekningAvEgenkapitalOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper") {
        settUniktFelt(modell.unntakForRentebegrensningFastland.spesifikasjonAvOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper_samletOekningAvEgenkapital) {
            (forekomsterAv(modell.unntakForRentebegrensningFastland.spesifikasjonAvOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper_spesifikasjonAvOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipperPerKonto) summerVerdiFraHverForekomst {
                forekomstType.positivEffektPaaEgenkapital.tall()
            }).somHeltall()
        }
    }

    val samletReduksjonAvEgenkapitalOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper = kalkyle("samletReduksjonAvEgenkapitalOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper") {
        settUniktFelt(modell.unntakForRentebegrensningFastland.spesifikasjonAvOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper_samletReduksjonAvEgenkapital) {
            (forekomsterAv(modell.unntakForRentebegrensningFastland.spesifikasjonAvOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper_spesifikasjonAvOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipperPerKonto) summerVerdiFraHverForekomst {
                forekomstType.negativEffektPaaEgenkapital.tall()
            }).somHeltall()
        }
    }

    val samletOekningAvBalansesumOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper =
        kalkyle("samletOekningAvBalansesumOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper") {
            settUniktFelt(modell.unntakForRentebegrensningFastland.spesifikasjonAvOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper_samletOekningAvBalansesum) {
                (forekomsterAv(modell.unntakForRentebegrensningFastland.spesifikasjonAvOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper_spesifikasjonAvOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipperPerKonto) summerVerdiFraHverForekomst {
                    forekomstType.positivEffektPaaBalansesum.tall()
                }).somHeltall()
            }
        }

    val samletReduksjonAvBalansesumOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper = kalkyle("samletReduksjonAvBalansesumOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper") {
        settUniktFelt(modell.unntakForRentebegrensningFastland.spesifikasjonAvOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper_samletReduksjonAvBalansesum) {
            (forekomsterAv(modell.unntakForRentebegrensningFastland.spesifikasjonAvOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper_spesifikasjonAvOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipperPerKonto) summerVerdiFraHverForekomst {
                forekomstType.negativEffektPaaBalansesum.tall()
            }).somHeltall()
        }
    }

    val samletOekningAvEgenkapitalJusteringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet =
        kalkyle("samletOekningAvEgenkapitalJusteringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet") {
            settUniktFelt(modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_samletOekningAvEgenkapital) {
                (modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_positivForretningsverdi +
                    modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_merverdiFraKonsernregnskap +
                    modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_utsattSkatteforpliktelseKnyttetTilMerverdi
                    ).somHeltall()
            }
        }

    val samletReduksjonAvEgenkapitalJusteringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet = kalkyle("samletReduksjonAvEgenkapitalJusteringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet") {
        settUniktFelt(modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_samletReduksjonAvEgenkapital) {
            (modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_negativForretningsverdi +
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_mindreverdiFraKonsernregnskap +
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_utsattSkattefordelKnyttetTilMindreverdi +
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_aksjeOgAndel
                ).somHeltall()
        }
    }

    val samletOekningAvBalansesumJusteringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet = kalkyle("samletOekningAvBalansesumJusteringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet") {
        settUniktFelt(modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_samletOekningAvBalansesum) {
            (modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_positivForretningsverdi +
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_merverdiFraKonsernregnskap +
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_gjeldVerdsattHoeyereIKonsernregnskap
                ).somHeltall()
        }
    }

    val samletReduksjonAvBalansesumJusteringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet = kalkyle("samletReduksjonAvBalansesumJusteringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet") {
        settUniktFelt(modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_samletReduksjonAvBalansesum) {
            (modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_negativForretningsverdi +
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_mindreverdiFraKonsernregnskap +
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_gjeldVerdsattLavereIKonsernregnskap +
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_aksjeOgAndel +
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_fordringMotSelskapMvSomErKonsolidertLinjeForLinjeIKonsernregnskapet
                ).somHeltall()
        }
    }

    private fun lavesteTallAv(vararg args: BigDecimal?): BigDecimal? = if (args.contains(null)) {
        null
    } else {
        args.toList().filterNotNull().minOrNull()
    }

    override fun kalkylesamling(): Kalkylesamling {
        return Kalkylesamling(
            samletRentekostnadOgGarantiprovisjonKalkyle,
            andelAvRentekostnadSelskapMvISammeKonsernKalkyle,
            andelAvRentekostnadAnnenNaerstaaendePartKalkyle,
            nettoRentekostnadKalkyle,
            totalRentekostnadBetaltTilSelskapMvISammeKonsernKalkyle,
            totalRenteinntektMottattFraSelskapMvISammeKonsernKalkyle,
            totalRentekostnadBetaltTilAnnenNaerstaaendePartKalkyle,
            totalRenteinntektMottattFraAnnenNaerstaaendePartKalkyle,
            totalNettoRentekostnadTilSelskapISammeKonsernKalkyle,
            nettoRentekostnadTilAnnenNaerstaaendePartUtenforKonsernKalkyle,
            totalNettoRentekostnadTilNaerstaaendeMvKalkyle,
            samletMottattKonsernbidrag,
            sumAndelAvMottattKonsernbidragSomErAvgittTilAnnetSelskap,
            fradragForKonsernbidragSomSkalEkskluderes,
            grunnlagForRentefradragsrammeKalkyle,
            nettoRentekostnadBeregningsgrunnlagTilleggEllerFradragIInntektKalkyle,
            rentefradragsrammeKalkyle,
            differanseMellomNettoRentekostnadOgRentefradragsrammenKalkyle,
            tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsrammenKalkyle,
            egenkapitalandelIKonsernregnskapKalkyle,
            samletOekningAvEgenkapitalOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper,
            samletReduksjonAvEgenkapitalOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper,
            samletOekningAvEgenkapitalJusteringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet,
            samletReduksjonAvEgenkapitalJusteringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet,
            samletKorrigertEgenkapitalISelskapetEllerNorskDelAvKonsernetKalkyle,
            samletOekningAvBalansesumOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper,
            samletReduksjonAvBalansesumOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper,
            samletOekningAvBalansesumJusteringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet,
            samletReduksjonAvBalansesumJusteringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet,
            samletKorrigertBalansesumISelskapetEllerNorskDelAvKonsernetKalkyle,
            egenkapitalandelForSelskapetEllerNorskDelAvKonsernetKalkyle,
            tilbakefoertTilleggIInntektForSelskapIKonsernMvKalkyle,
            korrigertRentestoerrelse,
            tilleggIInntektForSelskapIKonsernMvSomFaarAvskaaretFradragForRenterTilAndreNaerstaaendeKalkyle,
            aaretsTilleggIInntektKalkyle,
            aaretsFradragIInntektKalkyle,
            tilleggEllerFradragIInntektSomFoelgeAvRentebegrensningKalkyle,
            fremfoertRentefradragFraTidligereAarInnenforAaretsTillatteRentefradragKalkyle,
            justeringForSdfEllerNokusKalkyle,
            fremfoerbartRentefradragIInntektIInntektsaaret,
            aaretsAnvendelseAvFremfoertRentefradragFraTidligereAarKalkyle,
            fremfoerbartRentefradragIInntektTidligereAar,
            fremfoerbarRentekostnadKalkyle,
        )
    }
}