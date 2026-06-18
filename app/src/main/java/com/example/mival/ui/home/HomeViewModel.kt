package com.example.mival.ui.home

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mival.R
import com.example.mival.data.model.Activity
import com.example.mival.data.model.Event
import com.example.mival.data.repository.firebase.FirebaseActivityRepository
import com.example.mival.data.repository.firebase.FirebaseEventRepository
import com.example.mival.data.repository.firebase.FirebaseMembershipRepository
import com.example.mival.data.repository.firebase.FirebaseStructureRepository
import com.example.mival.ui.adapter.BannerItem
import com.example.mival.ui.adapter.ValueItem
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val latestActivities: List<Activity> = emptyList(),
    val upcomingEvents: List<Event> = emptyList(),
    val membersCount: Int = 0,
    val activitiesCount: Int = 0,
    val eventsCount: Int = 0,
    val bannerItems: List<BannerItem> = emptyList(),
    val announcements: List<String> = emptyList(),
    val presidentWord: String = "",
    val presidentName: String = "",
    val values: List<ValueItem> = emptyList(),
    val hasAnimatedCounters: Boolean = false,
    val errorMessage: String? = null
)

class HomeViewModel : ViewModel() {

    private val _uiState = MutableLiveData(HomeUiState())
    val uiState: LiveData<HomeUiState> = _uiState

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        _uiState.value = _uiState.value?.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            try {
                // Les dépôts utilisent déjà Throwable en interne, mais on capture ici aussi par sécurité
                val activities = try { FirebaseActivityRepository.getAllActivities() } catch (e: Throwable) { emptyList() }
                val events = try { FirebaseEventRepository.getAllEvents() } catch (e: Throwable) { emptyList() }
                val teamMembers = try { FirebaseStructureRepository.getAllTeamMembers() } catch (e: Throwable) { emptyList() }
                val approvedMemberships = try { FirebaseMembershipRepository.getApprovedMemberships() } catch (e: Throwable) { emptyList() }

                val president = teamMembers.find {
                    val pos = it.position.lowercase()
                        .replace("é", "e")
                        .replace("è", "e")
                    pos.contains("president") && !pos.contains("vice")
                }
                
                val presidentName = if (president != null) {
                    "${president.firstname} ${president.lastname}".trim()
                } else {
                    ""
                }

                _uiState.value = HomeUiState(
                    isLoading = false,
                    latestActivities = activities.sortedByDescending { it.createdAt }.take(5),
                    upcomingEvents = events.take(3),
                    membersCount = teamMembers.size + approvedMemberships.size,
                    activitiesCount = activities.size,
                    eventsCount = events.size,
                    bannerItems = getBannerItems(),
                    announcements = getAnnouncements(),
                    presidentWord = getPresidentWord(),
                    presidentName = presidentName,
                    values = getValueItems(),
                    hasAnimatedCounters = _uiState.value?.hasAnimatedCounters ?: false,
                    errorMessage = null
                )
            } catch (e: Throwable) {
                Log.e("HomeViewModel", "Erreur fatale : ${e.message}", e)
                _uiState.value = HomeUiState(
                    isLoading = false,
                    bannerItems = getBannerItems(),
                    announcements = getAnnouncements(),
                    presidentWord = getPresidentWord(),
                    values = getValueItems(),
                    errorMessage = "Erreur de chargement des données"
                )
            }
        }
    }

    fun markCountersAnimated() {
        _uiState.value = _uiState.value?.copy(hasAnimatedCounters = true)
    }

    fun refresh() {
        _uiState.value = _uiState.value?.copy(hasAnimatedCounters = false)
        loadHomeData()
    }

    private fun getBannerItems(): List<BannerItem> {
        return listOf(
            BannerItem("MIVUKARDS ALUMNI", "Loyauté • Unité • Progrès", R.drawable.bg_hero_banner_1),
            BannerItem("Ensemble pour un avenir meilleur", "Rejoignez notre communauté de solidarité", R.drawable.bg_hero_banner_2),
            BannerItem("Agissons ensemble", "Chaque action compte pour le changement", R.drawable.bg_hero_banner_3)
        )
    }

    private fun getAnnouncements(): List<String> {
        return listOf(
            "📢 Assemblée générale le 25 Mars 2026 — Tous les membres sont invités !",
            "🎉 Nouvelle campagne de sensibilisation santé en cours à Kinshasa",
            "📋 Les inscriptions pour la formation en entrepreneuriat sont ouvertes"
        )
    }

    private fun getPresidentWord(): String {
        return "Chers membres et sympathisants, MIVUKARDS ALUMNI continue de grandir grâce à votre engagement sans faille. " +
                "Ensemble, nous avons touché des centaines de vies cette année. Notre mission de loyauté, d'unité et " +
                "de progrès reste plus que jamais notre boussole. Je vous invite à rester mobilisés pour les projets " +
                "à venir et à accueillir chaleureusement nos nouveaux membres. L'avenir de MIVUKARDS ALUMNI, c'est nous tous."
    }

    private fun getValueItems(): List<ValueItem> {
        return listOf(
            ValueItem(R.drawable.ic_solidarity, "Solidarité", "S'entraider pour avancer ensemble"),
            ValueItem(R.drawable.ic_heart, "Entraide", "Tendre la main à ceux qui en ont besoin"),
            ValueItem(R.drawable.ic_transparency, "Transparence", "Agir avec honnêteté et intégrité"),
            ValueItem(R.drawable.ic_engagement, "Engagement", "Se consacrer pleinement à notre cause")
        )
    }
}
