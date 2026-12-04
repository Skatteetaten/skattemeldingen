@file:Suppress("ClassName")

package no.skatteetaten.fastsetting.formueinntekt.skattemelding.upersonlig.beregning.kalkyle.kalkyler

import java.math.BigDecimal
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.beregningdsl.dsl.util.medAntallDesimaler
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.beregningdsl.dsl.util.somHeltall
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.beregningdsl.dsl.v2.beregner.HarKalkylesamling
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.beregningdsl.dsl.v2.beregner.Kalkylesamling
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.beregningdsl.dsl.v2.kalkyle.kalkyle
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.mapping.util.Sats
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.mapping.util.minsteVerdiAv
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.upersonlig.beregning.modell
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.upersonlig.beregning.modellNaering
import no.skatteetaten.fastsetting.formueinntekt.skattemelding.upersonlig.beregning.modellV4

object BegrensningAvRentefradragIKonsernOgMellomNaerstaaende : HarKalkylesamling {

    val forekomstType = modell.rentebegrensningFastland
    const val UNNTAKSREGEL_PAA_SELSKAPSNIVAA = "unntaksregelPaaSelskapsnivaa"
    const val UNNTAKSREGEL_PAA_NASJONALTNIVAA = "unntaksregelPaaNasjonaltNivaa"


    val samletRentekostnadOgGarantiprovisjonKalkyle = kalkyle("samletRentekostnadOgGarantiprovisjon") {
        val samletRentekostnadOgGarantiprovisjon = forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_totalRentekostnad +
            forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_garantiprovisjonForGjeld

        hvis(forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletGjeldVedInngangenTilInntektsaaret.harVerdi()
            || forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletGjeldVedUtgangenAvInntektsaaret.harVerdi()
            || forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletGjeldTilNaerstaaendeVedInngangenTilInntektsaaret.harVerdi()
            || forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletGjeldTilNaerstaaendeVedUtgangenAvInntektsaaret.harVerdi()
        ) {
            settUniktFelt(forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletRentekostnadOgGarantiprovisjon) {
                samletRentekostnadOgGarantiprovisjon
            }
        }

        hvis(forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletGjeldVedInngangenTilInntektsaaret.harVerdi()
            || forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletGjeldVedUtgangenAvInntektsaaret.harVerdi()
            || forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletGjeldTilNaerstaaendeVedInngangenTilInntektsaaret.harVerdi()
            || forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletGjeldTilNaerstaaendeVedUtgangenAvInntektsaaret.harVerdi()
        ) {
            settUniktFelt(forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletRentekostnadOgGarantiprovisjon) {
                samletRentekostnadOgGarantiprovisjon
            }
        }
    }

    val andelAvRentekostnadSelskapMvISammeKonsernKalkyle = kalkyle("andelAvRentekostnadSelskapMvISammeKonsern") {
        val samletGjeldTilNaerstaaende =
            forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletGjeldTilNaerstaaendeVedInngangenTilInntektsaaret +
                forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletGjeldTilNaerstaaendeVedUtgangenAvInntektsaaret
        val samletGjeld =
            forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletGjeldVedInngangenTilInntektsaaret +
                forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletGjeldVedUtgangenAvInntektsaaret
        val rentekostnad = forekomstType.filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_samletRentekostnadOgGarantiprovisjon
        hvis(samletGjeldTilNaerstaaende.harVerdi() && samletGjeld.erPositiv() && rentekostnad.harVerdi()) {
            settUniktFelt(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_filialensRentekostnadOgGarantiprovisjonTilSelskapMvISammeIKonsern_andelAvRentekostnad) {
                ((samletGjeldTilNaerstaaende / samletGjeld) * rentekostnad).somHeltall()
            }
        }
    }

    val andelAvRentekostnadAnnenNaerstaaendePartKalkyle = kalkyle("andelAvRentekostnadAnnenNaerstaaendePart") {
        val samletGjeldTilNaerstaaende =
            forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletGjeldTilNaerstaaendeVedInngangenTilInntektsaaret +
                forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletGjeldTilNaerstaaendeVedUtgangenAvInntektsaaret
        val samletGjeld =
            forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletGjeldVedInngangenTilInntektsaaret +
                forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletGjeldVedUtgangenAvInntektsaaret
        val rentekostnad = forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_samletRentekostnadOgGarantiprovisjon
        hvis(samletGjeldTilNaerstaaende.harVerdi() && samletGjeld.erPositiv() && rentekostnad.harVerdi()) {
            settUniktFelt(forekomstType.filialensRentekostnadOgGarantiprovisjonTilAnnenNaerstaaendePartUtenforKonsern_andelAvRentekostnad) {
                ((samletGjeldTilNaerstaaende / samletGjeld) * rentekostnad).somHeltall()
            }
        }
    }

    val nettoRentekostnadKalkyle = kalkyle("nettoRentekostnad") {
        settUniktFelt(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_nettoRentekostnad) {
            forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_totalRentekostnad +
                forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_garantiprovisjonForGjeld -
                forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_totalRenteinntekt -
                forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_gevinstVedRealisasjonAvOverEllerUnderkursobligasjon +
                forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_tapVedRealisasjonAvOverEllerUnderkursobligasjon -
                forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_gevinstVedRealisasjonAvSammensattMengdegjeldsbrevEllerFordringSomIkkeSkalDekomponeres +
                forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_tapVedRealisasjonAvSammensattMengdegjeldsbrevEllerFordringSomIkkeSkalDekomponeres
        }
    }

    val totalRentekostnadBetaltTilSelskapMvISammeKonsernKalkyle = kalkyle("totalRentekostnadBetaltTilSelskapMvISammeKonsern") {
        settUniktFelt(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalRentekostnadBetaltTilSelskapMvISammeKonsern) {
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

    val totalRenteinntektMottattFraSelskapMvISammeKonsernKalkyle = kalkyle("totalRenteinntektMottattFraSelskapMvISammeKonsern") {
        settUniktFelt(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalRenteinntektMottattFraSelskapMvISammeKonsern) {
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

    val totalRentekostnadBetaltTilAnnenNaerstaaendePartKalkyle = kalkyle("totalRentekostnadBetaltTilAnnenNaerstaaendePart") {
        settUniktFelt(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalRentekostnadBetaltTilAnnenNaerstaaendePart) {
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

    val totalRenteinntektMottattFraAnnenNaerstaaendePartKalkyle = kalkyle("totalRenteinntektMottattFraAnnenNaerstaaendePart") {
        settUniktFelt(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalRenteinntektMottattFraAnnenNaerstaaendePart) {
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

    val totalNettoRentekostnadTilSelskapISammeKonsernKalkyle = kalkyle("totalNettoRentekostnadTilSelskapISammeKonsern") {
        settUniktFelt(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalNettoRentekostnadTilSelskapISammeKonsern) {
            forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalRentekostnadBetaltTilSelskapMvISammeKonsern -
                forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalRenteinntektMottattFraSelskapMvISammeKonsern
        }
    }

    val nettoRentekostnadTilAnnenNaerstaaendePartUtenforKonsernKalkyle = kalkyle("nettoRentekostnadTilAnnenNaerstaaendePartUtenforKonsern") {
        settUniktFelt(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_nettoRentekostnadTilAnnenNaerstaaendePartUtenforKonsern) {
            forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalRentekostnadBetaltTilAnnenNaerstaaendePart -
                forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalRenteinntektMottattFraAnnenNaerstaaendePart
        }
    }

    val totalNettoRentekostnadTilNaerstaaendeMvKalkyle = kalkyle("totalNettoRentekostnadTilNaerstaaendeMv") {
        settUniktFelt(forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalNettoRentekostnaderTilNaerstaaendeMv) {
            forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalNettoRentekostnadTilSelskapISammeKonsern +
                forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_nettoRentekostnadTilAnnenNaerstaaendePartUtenforKonsern
        }
    }

    val grunnlagForRentefradragsrammeKalkyle = kalkyle("grunnlagForRentefradragsramme") {
        hvis(harForekomsterAv(forekomstType)) {
            settUniktFelt(forekomstType.beregningsgrunnlagForRentefradragsramme_grunnlagForRentefradragsramme) {
                modell.inntektOgUnderskudd.inntektFoerFradragForEventueltAvgittKonsernbidrag -
                    modell.inntektOgUnderskudd.inntektsfradrag_samletAvgittKonsernbidrag +
                    modell.rederiskatteordning_gevinstkonto.inntektsfoeringAvGevinstkonto +
                    forekomstType.beregningsgrunnlagForRentefradragsramme_tilleggForSkattemessigAvskrivning -
                    modellNaering.spesifikasjonAvAnleggsmiddel_spesifikasjonVedBeregningAvRentefradragsramme.tilleggForSkattemessigAvskrivningAndelSvalbard -
                    forekomstType.beregningsgrunnlagForRentefradragsramme_periodisertLeiekostnad -
                    forekomstType.beregningsgrunnlagForRentefradragsramme_direkteInntektsfoertVederlagForAvskrevetAnleggsmiddel +
                    modellNaering.spesifikasjonAvAnleggsmiddel_spesifikasjonVedBeregningAvRentefradragsramme.direkteInntektsfoertVederlagForAvskrevetAnleggsmiddelAndelSvalbard -
                    forekomstType.beregningsgrunnlagForRentefradragsramme_fradragForKonsernbidragSomSkalEkskluderes +
                    forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_nettoRentekostnad
            }
        }
    }

    val nettoRentekostnadBeregningsgrunnlagTilleggEllerFradragIInntektKalkyle =
        kalkyle("nettoRentekostnadBeregningsgrunnlagTilleggEllerFradragIInntekt") {
            settUniktFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_nettoRentekostnad) {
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

    val rentefradragsrammeKalkyle = kalkyle("rentefradragsramme") {
        hvis(harForekomsterAv(forekomstType)) {
            hvis(forekomstType.beregningsgrunnlagForRentefradragsramme_grunnlagForRentefradragsramme.erPositiv()) {
                settUniktFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_rentefradragsramme) {
                    (forekomstType.beregningsgrunnlagForRentefradragsramme_grunnlagForRentefradragsramme * satser!!.sats(
                        Sats.rentebegrensning_fradragsrammeProsent
                    )).somHeltall()
                }
            }
            hvis(
                forekomstType.beregningsgrunnlagForRentefradragsramme_grunnlagForRentefradragsramme.erNegativ() ||
                    forekomstType.beregningsgrunnlagForRentefradragsramme_grunnlagForRentefradragsramme lik 0
            ) {
                settUniktFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_rentefradragsramme) {
                    BigDecimal.ZERO
                }
            }
        }
    }


    val differanseMellomNettoRentekostnadOgRentefradragsrammenKalkyle = kalkyle("differanseMellomNettoRentekostnadOgRentefradragsrammen") {
        hvis(inntektsaar.gjeldendeInntektsaar < 2025
            || (forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_nettoRentekostnad.harVerdi())) {
            settUniktFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_differanseMellomNettoRentekostnadOgRentefradragsrammen) {
                forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_nettoRentekostnad -
                    forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_rentefradragsramme
            }
        }
    }

    val tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsrammenKalkyle =
        kalkyle("tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsrammenKalkyle") {
            hvis(forekomstType.erKonsernIhtRegelverkForRentebegrensning.erUsann()) {
                settUniktFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme) {
                    if (forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnad_nettoRentekostnad mindreEllerLik satser!!.sats(
                            Sats.rentebegrensning_grensebeloepUtenforKonsern
                        )
                    ) {
                        BigDecimal.ZERO
                    } else {
                        if (inntektsaar.gjeldendeInntektsaar <= 2025) {
                            minsteVerdiAv(
                                forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_differanseMellomNettoRentekostnadOgRentefradragsrammen.tall(),
                                forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_nettoRentekostnadTilAnnenNaerstaaendePartUtenforKonsern.tall()
                            ) medMinimumsverdi 0
                        } else {
                            minsteVerdiAv(
                                forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_differanseMellomNettoRentekostnadOgRentefradragsrammen.tall(),
                                forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalNettoRentekostnaderTilNaerstaaendeMv.tall()
                            ) medMinimumsverdi 0
                        }
                    }
                }
            }
            hvis(forekomstType.erKonsernIhtRegelverkForRentebegrensning.erSann()) {
                settUniktFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme) {
                    if (
                        forekomstType.harRentekostnadLavereEnnTerskelbeloepPerNorskDelAvKonsern.erSann() &&
                        ((forekomstType.annetForetakRapportererPaaVegneAvKonsern.erSann() && forekomstType.annetForetakSomRapportererPaaVegneAvKonsern_identifikator.harVerdi()) ||
                            ((forekomstType.annetForetakRapportererPaaVegneAvKonsern.erUsann() ||
                                forekomstType.annetForetakRapportererPaaVegneAvKonsern.harIkkeVerdi()) &&
                                !generiskModell.verdiFor(forekomstType.annetSelskapIKonsern.selskapetsOrganisasjonsnummer)
                                    .isNullOrBlank() &&
                                !generiskModell.verdiFor(forekomstType.annetSelskapIKonsern.nettoFradragsfoertRentekostnad)
                                    .isNullOrBlank()))
                    ) {
                        BigDecimal.ZERO
                    } else {
                        minsteVerdiAv(
                            forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_nettoRentekostnad.tall(),
                            forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_differanseMellomNettoRentekostnadOgRentefradragsrammen.tall()
                        ) medMinimumsverdi 0
                    }
                }
            }
        }

    val tilbakefoertTilleggIInntektForSelskapIKonsernMvKalkyle =
        kalkyle("tilbakefoertTilleggIInntektForSelskapIKonsernMv") {
            hvis(
                forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme.erPositiv()
                    && forekomstType.erKonsernIhtRegelverkForRentebegrensning.erSann()
                    && modell.unntakForRentebegrensningFastland.unntakForRentebegrensningSkalBekreftesAvRevisor.erSann()
                    && modell.unntakForRentebegrensningFastland.anvendtUnntaksregel_unntaksregeltype.verdi() == UNNTAKSREGEL_PAA_SELSKAPSNIVAA
                    && modell.unntakForRentebegrensningFastland.opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_egenkapitalVedUtgangenAvRegnskapsaaretFoerInntektsaaret.harVerdi()
                    && modell.unntakForRentebegrensningFastland.opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_balansesumVedUtgangenAvRegnskapsaaretFoerInntektsaaret.harVerdi()
                    && (modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_positivEgenkapitalIKonsernregnskapGlobalt.harVerdi()
                    || modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_negativEgenkapitalIKonsernregnskapGlobalt.harVerdi()
                    )
                    && modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_balansesumIKonsernregnskapGlobalt.harVerdi()
                    && ((modell.unntakForRentebegrensningFastland.opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_egenkapitalandelForSelskapetEllerNorskDelAvKonsernet + 2) stoerreEllerLik modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_egenkapitalandelIKonsernregnskap)
            ) {
                settUniktFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilbakefoertTilleggIInntektForSelskapIKonsernMv) {
                    forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme.tall().somHeltall()
                }
            }
            hvis(
                forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme.erPositiv()
                    && forekomstType.erKonsernIhtRegelverkForRentebegrensning.erSann()
                    && modell.unntakForRentebegrensningFastland.unntakForRentebegrensningSkalBekreftesAvRevisor.erSann()
                    && modell.unntakForRentebegrensningFastland.anvendtUnntaksregel_unntaksregeltype.verdi() == UNNTAKSREGEL_PAA_NASJONALTNIVAA
            ) {
                hvis(
                    modell.unntakForRentebegrensningFastland.anvendtUnntaksregel_erHelnorskKonsern.erSann()
                        && modell.unntakForRentebegrensningFastland.anvendtUnntaksregel_selskapetErInkludertIAnnenInnrapportering.erUsann()
                        && !generiskModell.verdiFor(modell.unntakForRentebegrensningFastland.anvendtUnntaksregel_annetSelskapINorskDelAvEllerInnenlandskKonsern.selskapetsOrganisasjonsnummer)
                        .isNullOrBlank()
                ) {
                    settUniktFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilbakefoertTilleggIInntektForSelskapIKonsernMv) {
                        forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme.tall().somHeltall()
                    }
                }
                hvis(
                    modell.unntakForRentebegrensningFastland.anvendtUnntaksregel_selskapetErInkludertIAnnenInnrapportering.erSann()
                        && modell.unntakForRentebegrensningFastland.anvendtUnntaksregel_annetSelskapSomRapportererPaaVegneAvKonsern_identifikator.harVerdi()
                ) {
                    settUniktFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilbakefoertTilleggIInntektForSelskapIKonsernMv) {
                        forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme.tall().somHeltall()
                    }
                }
                hvis(
                    modell.unntakForRentebegrensningFastland.anvendtUnntaksregel_erHelnorskKonsern.erUsann()
                        && modell.unntakForRentebegrensningFastland.anvendtUnntaksregel_selskapetErInkludertIAnnenInnrapportering.erUsann()
                        && !generiskModell.verdiFor(modell.unntakForRentebegrensningFastland.anvendtUnntaksregel_annetSelskapINorskDelAvEllerInnenlandskKonsern.selskapetsOrganisasjonsnummer)
                        .isNullOrBlank()
                        && modell.unntakForRentebegrensningFastland.opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_egenkapitalVedUtgangenAvRegnskapsaaretFoerInntektsaaret.harVerdi()
                        && modell.unntakForRentebegrensningFastland.opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_balansesumVedUtgangenAvRegnskapsaaretFoerInntektsaaret.harVerdi()
                        && (modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_positivEgenkapitalIKonsernregnskapGlobalt.harVerdi()
                        || modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_negativEgenkapitalIKonsernregnskapGlobalt.harVerdi())
                        && modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_balansesumIKonsernregnskapGlobalt.harVerdi()
                        && ((modell.unntakForRentebegrensningFastland.opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_egenkapitalandelForSelskapetEllerNorskDelAvKonsernet + 2) stoerreEllerLik modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_egenkapitalandelIKonsernregnskap)
                ) {
                    settUniktFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilbakefoertTilleggIInntektForSelskapIKonsernMv) {
                        forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme.tall().somHeltall()
                    }
                }
            }
        }

    val korrigertRentestoerrelse = kalkyle("korrigertRentestoerrelse") {
        val skalSetteFelt2024 = inntektsaar.gjeldendeInntektsaar <= 2024 &&
            forekomstType.erKonsernIhtRegelverkForRentebegrensning.erSann() &&
            (forekomstType.harRentekostnadLavereEnnTerskelbeloepPerNorskDelAvKonsern.erSann() &&
                (forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme.harIkkeVerdi() ||
                    forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme lik 0)) ||
            (modell.unntakForRentebegrensningFastland.anvendtUnntaksregel_unntaksregeltype.harVerdi() &&
                (forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilbakefoertTilleggIInntektForSelskapIKonsernMv.harVerdi() ||
                    forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme lik 0)
                )
        val skalSetteFelt2025 = inntektsaar.gjeldendeInntektsaar >= 2025 &&
            forekomstType.erKonsernIhtRegelverkForRentebegrensning.erSann()

        hvis( skalSetteFelt2024 || skalSetteFelt2025) {
            var verdi =
                modell.rentebegrensningFastland.grunnlagForBeregningAvSelskapetsNettoRentekostnad_nettoRentekostnad.tall()
            val totalNettoRentekostnadTilSelskapISammeKonsern =
                modell.rentebegrensningFastland.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_totalNettoRentekostnadTilSelskapISammeKonsern.tall()

            if (totalNettoRentekostnadTilSelskapISammeKonsern.erNegativ()) {
                verdi -= totalNettoRentekostnadTilSelskapISammeKonsern
            }
            hvis(verdi.erPositiv()) {
                settUniktFelt(modell.rentebegrensningFastland.beregningsgrunnlagTilleggEllerFradragIInntekt_korrigertRentestoerrelse) {
                    verdi
                }
            }
        }
    }

    val tilleggIInntektForSelskapIKonsernMvSomFaarAvskaaretFradragForRenterTilAndreNaerstaaendeKalkyle =
        kalkyle("tilleggIInntektForSelskapIKonsernMvSomFaarAvskaaretFradragForRenterTilAndreNaerstaaende") {
                val skalSetteFelt2024 = inntektsaar.gjeldendeInntektsaar <= 2024
                    && forekomstType.erKonsernIhtRegelverkForRentebegrensning.erSann()
                    && forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_korrigertRentestoerrelse.harVerdi()
                    && forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_korrigertRentestoerrelse stoerreEnn satser!!.sats(Sats.rentebegrensning_grensebeloepUtenforKonsern)
                    && forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_korrigertRentestoerrelse stoerreEnn forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_rentefradragsramme
                    && forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_nettoRentekostnadTilAnnenNaerstaaendePartUtenforKonsern.erPositiv()

                hvis(skalSetteFelt2024) {
                    settUniktFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektForSelskapIKonsernMvSomFaarAvskaaretFradragForRenterTilAndreNaerstaaende) {
                        minsteVerdiAv(
                            forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_nettoRentekostnadTilAnnenNaerstaaendePartUtenforKonsern.tall(),
                            (forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_korrigertRentestoerrelse - forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_rentefradragsramme)
                        )
                    }
                }

            val skalSetteFelt2025 = inntektsaar.gjeldendeInntektsaar >= 2025
                && forekomstType.erKonsernIhtRegelverkForRentebegrensning.erSann()
                && forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_korrigertRentestoerrelse.harVerdi()
                && forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_korrigertRentestoerrelse stoerreEnn satser!!.sats(Sats.rentebegrensning_grensebeloepUtenforKonsern)
                && ((forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme.harIkkeVerdi()
                || forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme lik 0)
                || (forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme.harVerdi()
                && forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme.verdi() == forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilbakefoertTilleggIInntektForSelskapIKonsernMv.verdi()))

            hvis(skalSetteFelt2025) {
                settUniktFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektForSelskapIKonsernMvSomFaarAvskaaretFradragForRenterTilAndreNaerstaaende) {
                    (minsteVerdiAv(
                        forekomstType.grunnlagForBeregningAvSelskapetsNettoRentekostnadTilNaerstaaendeMv_nettoRentekostnadTilAnnenNaerstaaendePartUtenforKonsern.tall(),
                        (forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_korrigertRentestoerrelse - forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_rentefradragsramme)
                    ) medMinimumsverdi 0) ?: BigDecimal.ZERO
                }
             }
        }

    val aaretsTilleggIInntektKalkyle = kalkyle("aaretsTilleggIInntekt") {
        settUniktFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsTilleggIInntekt) {
            (forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvAtNettoRentekostnadOverstigerRentefradragsramme -
                forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilbakefoertTilleggIInntektForSelskapIKonsernMv +
                forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektForSelskapIKonsernMvSomFaarAvskaaretFradragForRenterTilAndreNaerstaaende) medMinimumsverdi 0
        }
    }

    val aaretsFradragIInntektKalkyle = kalkyle("aaretsFradragIInntekt") {
        hvis(
            forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_differanseMellomNettoRentekostnadOgRentefradragsrammen mindreEllerLik 0 &&
                (forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsTilleggIInntekt lik 0 ||
                    forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsTilleggIInntekt.harIkkeVerdi())
        ) {
            val sumFremfoertRentefradragFraTidligereAar = forekomsterAv(forekomstType.rentefradragTilFremfoeringTidligereAar) summerVerdiFraHverForekomst {
                forekomstType.fremfoertRentefradragFraTidligereAar.tall()
            }
            hvis (sumFremfoertRentefradragFraTidligereAar.erPositiv()) {
                settUniktFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsFradragIInntekt) {
                    minsteVerdiAv(
                        forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_differanseMellomNettoRentekostnadOgRentefradragsrammen.tall().absoluttverdi(),
                        sumFremfoertRentefradragFraTidligereAar
                    )
                }
            }
        }
    }

    val tilleggEllerFradragIInntektSomFoelgeAvRentebegrensningKalkyle = kalkyle("tilleggIInntektSomFoelgeAvRentebegrensning") {
        val tilleggEllerFradragIInntektSomFoelgeAvRentebegrensning = forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsTilleggIInntekt -
            forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsFradragIInntekt
        if (tilleggEllerFradragIInntektSomFoelgeAvRentebegrensning.erPositiv()) {
            settUniktFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvRentebegrensning) {
                tilleggEllerFradragIInntektSomFoelgeAvRentebegrensning
            }
        } else {
            settUniktFelt(forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_fradragIInntektSomFoelgeAvRentebegrensning) {
                tilleggEllerFradragIInntektSomFoelgeAvRentebegrensning.absoluttverdi()
            }
        }
    }

    val fremfoertRentefradragFraTidligereAarInnenforAaretsTillatteRentefradragKalkyle = kalkyle("fremfoertRentefradragFraTidligereAarInnenforAaretsTillatteRentefradrag") {
        val sumFremfoertRentefradragFraTidligereAar = forekomsterAv(forekomstType.rentefradragTilFremfoeringTidligereAar) summerVerdiFraHverForekomst {
            forekomstType.fremfoertRentefradragFraTidligereAar.tall()
        }
        hvis (sumFremfoertRentefradragFraTidligereAar.erPositiv() && forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_nettoRentekostnad.stoerreEllerLik(0)) {
            val nettoRentekostnad = (forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_nettoRentekostnad -
                forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_tilleggIInntektSomFoelgeAvRentebegrensning +
                forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_fradragIInntektSomFoelgeAvRentebegrensning) medMinimumsverdi 0
            settUniktFelt(forekomstType.rentefradragTilFremfoeringIInntektsaaret_fremfoertRentefradragFraTidligereAarInnenforAaretsTillatteRentefradrag) {
                minsteVerdiAv(sumFremfoertRentefradragFraTidligereAar, nettoRentekostnad)
            }
        }
    }

    val fremfoerbartRentefradragIInntektIInntektsaaret = kalkyle("fremfoerbartRentefradragIInntektIInntektsaaret") {
        settUniktFelt(forekomstType.rentefradragTilFremfoeringIInntektsaaret_fremfoerbartRentefradragIInntekt) {
            (forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsTilleggIInntekt +
                forekomstType.rentefradragTilFremfoeringIInntektsaaret_fremfoertRentefradragFraTidligereAarInnenforAaretsTillatteRentefradrag -
                forekomstType.beregningsgrunnlagTilleggEllerFradragIInntekt_aaretsFradragIInntekt -
                forekomstType.rentefradragTilFremfoeringIInntektsaaret_justeringForSdfEllerNokus) medMinimumsverdi 0
        }
    }

    val aaretsAnvendelseAvFremfoertRentefradragFraTidligereAarKalkyle = kalkyle("aaretsAnvendelseAvFremfoertRentefradragFraTidligereAar") {
        val inntektsaar = inntektsaar
        var resterendeFremfoertRentefradrag = forekomstType.rentefradragTilFremfoeringIInntektsaaret_fremfoertRentefradragFraTidligereAarInnenforAaretsTillatteRentefradrag.tall()
        forekomsterAv(forekomstType.rentefradragTilFremfoeringTidligereAar) der {
            forekomstType.inntektsaar stoerreEllerLik (inntektsaar.gjeldendeInntektsaar - 10)
        } transformerListe {
            liste -> liste.sortedBy { it.generiskModell.verdiFor(it.forekomstType.inntektsaar) }
        } forHverForekomst {
            hvis (resterendeFremfoertRentefradrag.erPositiv()) {
                val aaretsAnvendelseAvFremfoertRentefradragFraTidligereAar =
                    forekomstType.fremfoertRentefradragFraTidligereAar.tall() medMaksimumsverdi resterendeFremfoertRentefradrag
                settFelt(forekomstType.aaretsAnvendelseAvFremfoertRentefradragFraTidligereAar) {
                    aaretsAnvendelseAvFremfoertRentefradragFraTidligereAar
                }
                resterendeFremfoertRentefradrag -= aaretsAnvendelseAvFremfoertRentefradragFraTidligereAar
            }
        }
    }

    val fremfoerbartRentefradragIInntektTidligereAar = kalkyle("fremfoerbartRentefradragIInntektTidligereAar") {
        forAlleForekomsterAv(forekomstType.rentefradragTilFremfoeringTidligereAar) {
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
        val sumFremfoerbarRentefradragIInntekt = forekomsterAv(forekomstType.rentefradragTilFremfoeringTidligereAar) summerVerdiFraHverForekomst {
            forekomstType.fremfoerbartRentefradragIInntekt.tall()
        }
        settUniktFelt(forekomstType.fremfoerbarRentekostnad) {
            sumFremfoerbarRentefradragIInntekt + forekomstType.rentefradragTilFremfoeringIInntektsaaret_fremfoerbartRentefradragIInntekt
        }
    }

    val samletMottattKonsernbidrag = kalkyle("samletMottattKonsernbidrag") {
        settUniktFelt(forekomstType.beregningsgrunnlagForRentefradragsramme_samletMottattKonsernbidrag) {
            forekomsterAv(forekomstType.beregningsgrunnlagForRentefradragsramme_konsernbidragPerMotpart) summerVerdiFraHverForekomst {
                forekomstType.mottattBeloep.tall()
            }
        }
    }

    val sumAndelAvMottattKonsernbidragSomErAvgittTilAnnetSelskap = kalkyle("sumAndelAvMottattKonsernbidragSomErAvgittTilAnnetSelskap") {
        if (inntektsaar.tekniskInntektsaar >= 2025) {
            settUniktFelt(forekomstType.beregningsgrunnlagForRentefradragsramme_sumAndelAvMottattKonsernbidragSomErAvgittTilAnnetSelskap) {
                forekomsterAv(forekomstType.beregningsgrunnlagForRentefradragsramme_konsernbidragPerMotpart.spesifikasjonAvAvgittAndelAvKonsernbidrag) summerVerdiFraHverForekomst {
                    forekomstType.andelAvMottattKonsernbidragSomErAvgittTilAnnetSelskap.tall()
                }
            }
        } else {
            settUniktFelt(modellV4.rentebegrensning.beregningsgrunnlagForRentefradragsramme_sumAndelAvMotattKonsernbidragSomErAvgittTilAnnetSelskap) {
                forekomsterAv(modellV4.rentebegrensning.beregningsgrunnlagForRentefradragsramme_konsernbidragPerMotpart.spesifikasjonAvAvgittAndelAvKonsernbidrag) summerVerdiFraHverForekomst {
                    forekomstType.andelAvMotattKonsernbidragSomErAvgittTilAnnetSelskap.tall()
                }
            }
        }
    }

    val fradragForKonsernbidragSomSkalEkskluderes = kalkyle("fradragForKonsernbidragSomSkalEkskluderes") {
        settUniktFelt(forekomstType.beregningsgrunnlagForRentefradragsramme_fradragForKonsernbidragSomSkalEkskluderes) {
            forekomstType.beregningsgrunnlagForRentefradragsramme_samletMottattKonsernbidrag -
                modellV4.rentebegrensning.beregningsgrunnlagForRentefradragsramme_sumAndelAvMotattKonsernbidragSomErAvgittTilAnnetSelskap - // før 2025
                modell.rentebegrensningFastland.beregningsgrunnlagForRentefradragsramme_sumAndelAvMottattKonsernbidragSomErAvgittTilAnnetSelskap // fra og med 2025
        }
    }

    val egenkapitalandelIKonsernregnskapKalkyle = kalkyle("egenkapitalandelIKonsernregnskap") {
        hvis(modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_positivEgenkapitalIKonsernregnskapGlobalt.tall().erPositiv()) {
            settUniktFelt(modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_egenkapitalandelIKonsernregnskap) {
                if (modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_balansesumIKonsernregnskapGlobalt.tall().erPositiv()) {
                    (modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_positivEgenkapitalIKonsernregnskapGlobalt.tall()
                        / modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_balansesumIKonsernregnskapGlobalt.tall()) * 100 medAntallDesimaler 2
                } else {
                    BigDecimal(100)
                }
            }
        }

        hvis(
            modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_positivEgenkapitalIKonsernregnskapGlobalt lik 0
                || modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_negativEgenkapitalIKonsernregnskapGlobalt stoerreEllerLik 0
        ) {
            settUniktFelt(modell.unntakForRentebegrensningFastland.konsernregnskapOgEgenkapitalandelIKonsern_egenkapitalandelIKonsernregnskap) {
                BigDecimal.ZERO
            }
        }
    }

    val samletKorrigertEgenkapitalISelskapetEllerNorskDelAvKonsernetKalkyle = kalkyle("samletKorrigertEgenkapitalISelskapetEllerNorskDelAvKonsernet") {
        settUniktFelt(modell.unntakForRentebegrensningFastland.opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_samletKorrigertEgenkapitalISelskapetEllerNorskDelAvKonsernet) {
            (modell.unntakForRentebegrensningFastland.opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_egenkapitalVedUtgangenAvRegnskapsaaretFoerInntektsaaret.tall() +
                modell.unntakForRentebegrensningFastland.spesifikasjonAvOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper_samletOekningAvEgenkapital -
                modell.unntakForRentebegrensningFastland.spesifikasjonAvOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper_samletReduksjonAvEgenkapital +
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_samletOekningAvEgenkapital -
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_samletReduksjonAvEgenkapital).somHeltall()
        }
    }

    val samletKorrigertBalansesumISelskapetEllerNorskDelAvKonsernetKalkyle = kalkyle("samletKorrigertBalansesumISelskapetEllerNorskDelAvKonsernet") {
        settUniktFelt(modell.unntakForRentebegrensningFastland.opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_samletKorrigertBalansesumISelskapetEllerNorskDelAvKonsernet) {
            (modell.unntakForRentebegrensningFastland.opplysningerOmSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_balansesumVedUtgangenAvRegnskapsaaretFoerInntektsaaret.tall() +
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

    val samletOekningAvBalansesumOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper = kalkyle("samletOekningAvBalansesumOmarbeidelseTilKonsernregnskapetsRegnskapsprinsipper") {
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

    val samletOekningAvEgenkapitalJusteringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet = kalkyle("samletOekningAvEgenkapitalJusteringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet") {
        settUniktFelt(modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_samletOekningAvEgenkapital) {
            (modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_positivForretningsverdi.tall() +
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_merverdiFraKonsernregnskap.tall() +
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_utsattSkatteforpliktelseKnyttetTilMerverdi.tall()
            ).somHeltall()
        }
    }

    val samletReduksjonAvEgenkapitalJusteringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet = kalkyle("samletReduksjonAvEgenkapitalJusteringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet") {
        settUniktFelt(modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_samletReduksjonAvEgenkapital) {
            (modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_negativForretningsverdi.tall() +
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_mindreverdiFraKonsernregnskap.tall() +
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_utsattSkattefordelKnyttetTilMindreverdi.tall() +
                modell.unntakForRentebegrensningFastland.justeringAvSelskapsregnskapetEllerKonsolidertBalanseForNorskDelAvKonsernet_aksjeOgAndel.tall()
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
            fremfoerbartRentefradragIInntektIInntektsaaret,
            aaretsAnvendelseAvFremfoertRentefradragFraTidligereAarKalkyle,
            fremfoerbartRentefradragIInntektTidligereAar,
            fremfoerbarRentekostnadKalkyle,
        )
    }
}