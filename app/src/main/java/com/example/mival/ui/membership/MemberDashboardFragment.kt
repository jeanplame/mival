package com.example.mival.ui.membership

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.content.res.ColorStateList
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.os.bundleOf
import com.example.mival.ui.membership.BenefitsAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import coil.load
import coil.transform.CircleCropTransformation
import com.example.mival.R
import com.example.mival.data.model.MemberBenefit
import com.example.mival.data.model.MemberProfile
import com.example.mival.databinding.FragmentMemberDashboardBinding
import com.example.mival.utils.SessionManager
import com.google.android.material.card.MaterialCardView
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textview.MaterialTextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Fragment affichant le dashboard du membre avec une interface modernisée.
 */
class MemberDashboardFragment : Fragment() {

    private var _binding: FragmentMemberDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private val viewModel: MemberDashboardViewModel by viewModels()
    private lateinit var benefitsAdapter: BenefitsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMemberDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())
        val currentUser = sessionManager.getLoggedInUser()

        if (currentUser == null) {
            binding.tvError.visibility = View.VISIBLE
            binding.tvError.text = getString(R.string.error_user_not_authenticated)
            return
        }

        setupUI()
        observeViewModel()

        // Charger les données
        viewModel.loadMemberProfile(currentUser.id)
        viewModel.loadMemberBenefits()
    }

    override fun onResume() {
        super.onResume()
        val currentUser = sessionManager.getLoggedInUser()
        if (currentUser != null) {
            viewModel.loadMemberProfile(currentUser.id)
        }
    }

    private fun setupUI() {
        // Bouton de modification du profil
        binding.btnEditProfile.setOnClickListener {
            try {
                findNavController().navigate(R.id.action_member_dashboard_to_member_profile_edit)
            } catch (_: Exception) {
                Snackbar.make(binding.root, getString(R.string.error_generic), Snackbar.LENGTH_SHORT).show()
            }
        }

        // Bouton de téléchargement du certificat
        binding.btnDownloadCertificate.setOnClickListener {
            Snackbar.make(binding.root, "Génération du certificat en cours...", Snackbar.LENGTH_LONG).show()
        }

        // Pas de toolbar dans cet écran — navigation gérée par le host

        // RecyclerView pour les avantages (réactif et performant)
        benefitsAdapter = BenefitsAdapter { benefit: MemberBenefit ->
            handleBenefitClick(benefit.icon.name)
        }
        binding.rvBenefits.apply {
            // Use GridLayoutManager defined in XML by span count or programmatically
            val spanCount = 2
            layoutManager = androidx.recyclerview.widget.GridLayoutManager(requireContext(), spanCount)
            adapter = benefitsAdapter
            setHasFixedSize(true)
        }
    }

    private fun observeViewModel() {
        viewModel.memberProfile.observe(viewLifecycleOwner) { profile ->
            if (profile != null) {
                displayMemberProfile(profile)
            }
        }

        viewModel.memberBenefits.observe(viewLifecycleOwner) { benefits ->
            displayBenefits(benefits)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressLoading.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            if (!error.isNullOrBlank()) {
                binding.tvError.visibility = View.VISIBLE
                binding.tvError.text = error
            }
        }
    }

    private fun displayMemberProfile(profile: MemberProfile) {
        binding.tvMemberName.text = getString(R.string.member_name_format, profile.firstname, profile.lastname).trim()
        binding.tvMemberEmail.text = profile.email

        val dateFormat = SimpleDateFormat("MM/yyyy", Locale.FRANCE)
        val dateText = if (profile.membershipApprovalDate > 0) {
            getString(R.string.member_since_format, dateFormat.format(Date(profile.membershipApprovalDate)))
        } else {
            getString(R.string.member_status_active)
        }
        binding.tvMemberSince.text = dateText

        // Photo de profil avec Coil
        binding.ivProfilePhoto.load(profile.photoUrl) {
            crossfade(true)
            placeholder(R.drawable.ic_person)
            error(R.drawable.ic_person)
            transformations(CircleCropTransformation())
        }

        // Cliquer sur la photo pour l'agrandir
        binding.cardProfileImage.setOnClickListener {
            if (profile.photoUrl.isNotBlank()) {
                findNavController().navigate(
                    R.id.nav_document_viewer,
                    bundleOf("url" to profile.photoUrl)
                )
            }
        }
    }

    private fun displayBenefits(benefits: List<MemberBenefit>) {
        // submit list to adapter (we initialize adapter during setupUI)
        benefitsAdapter.submitList(benefits)

        if (benefits.isEmpty()) {
            Snackbar.make(binding.root, getString(R.string.no_benefits_available), Snackbar.LENGTH_LONG).show()
        }
    }

    private fun createBenefitCard(benefit: MemberBenefit): MaterialCardView {
        val benefitColor = getBenefitColor(benefit.icon.name)
        // Card
        val card = MaterialCardView(requireContext()).apply {
            // GridLayout children with weight use width = 0
            layoutParams = GridLayout.LayoutParams().apply {
                width = 0
                height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                val m = dpToPx(8)
                setMargins(m, m, m, m)
            }
            cardElevation = dpToPx(2).toFloat()
            radius = dpToPx(8).toFloat()
            setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.white))
            isClickable = true
            isFocusable = true
            preventCornerOverlap = true
            useCompatPadding = true
        }

        // Container inside the card
        val container = LinearLayout(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            orientation = LinearLayout.VERTICAL
            val pad = dpToPx(12)
            setPadding(pad, pad, pad, pad)
        }

        // Icon
        val iconView = ImageView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(dpToPx(40), dpToPx(40)).apply { bottomMargin = dpToPx(12) }
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            setImageResource(getBenefitIcon(benefit.icon.name))
            setColorFilter(benefitColor)
            setBackgroundResource(R.drawable.bg_stat_icon_blue)
            // apply a very light tint to the background to match the icon color
            backgroundTintList = ColorStateList.valueOf(adjustAlpha(benefitColor, 0.08f))
            setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8))
            contentDescription = benefit.benefitName
        }

        // Title
        val titleView = MaterialTextView(requireContext()).apply {
            text = benefit.benefitName
            textSize = 14f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
            isClickable = false
            isFocusable = false
        }

        // Description
        val descView = MaterialTextView(requireContext()).apply {
            text = benefit.description
            textSize = 12f
            alpha = 0.85f
            setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
            setLines(2)
            ellipsize = android.text.TextUtils.TruncateAt.END
        }

        container.addView(iconView)
        container.addView(titleView)
        container.addView(descView)
        card.addView(container)

        // Click action with lightweight animation feedback
        card.setOnClickListener {
            // tiny scale animation on click
            try {
                val scaleDownX = ObjectAnimator.ofFloat(it, "scaleX", 0.97f)
                val scaleDownY = ObjectAnimator.ofFloat(it, "scaleY", 0.97f)
                val scaleUpX = ObjectAnimator.ofFloat(it, "scaleX", 1f)
                val scaleUpY = ObjectAnimator.ofFloat(it, "scaleY", 1f)
                val set = AnimatorSet()
                set.play(scaleDownX).with(scaleDownY)
                set.play(scaleUpX).with(scaleUpY).after(scaleDownX)
                set.duration = 120
                set.start()
            } catch (_: Exception) {}

            handleBenefitClick(benefit.icon.name)
        }

        return card
    }

    /** Convert dp to pixels */
    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()

    /** Retourne une couleur avec alpha appliqué (factor 0f..1f) */
    private fun adjustAlpha(color: Int, factor: Float): Int {
        val alpha = (255 * factor).toInt().coerceIn(0, 255)
        return ColorUtils.setAlphaComponent(color, alpha)
    }

    private fun handleBenefitClick(iconName: String) {
        try {
            when (iconName) {
                "GALLERY" -> findNavController().navigate(R.id.nav_gallery)
                "DOCUMENT" -> findNavController().navigate(R.id.nav_documents)
                "EVENT" -> findNavController().navigate(R.id.nav_events)
                else -> Snackbar.make(binding.root, "Accès au service exclusif", Snackbar.LENGTH_SHORT).show()
            }
        } catch (_: Exception) {}
    }

    private fun getBenefitIcon(iconName: String): Int {
        return when (iconName) {
            "GALLERY" -> R.drawable.ic_photo_library
            "DOCUMENT" -> R.drawable.ic_document
            "EVENT" -> R.drawable.ic_event
            "CERTIFICATE" -> R.drawable.ic_members
            "NETWORK" -> R.drawable.ic_people
            "PRIORITY" -> R.drawable.ic_star
            else -> R.drawable.ic_info
        }
    }

    private fun getBenefitColor(iconName: String): Int {
        return when (iconName) {
            "GALLERY" -> requireContext().getColor(R.color.mival_cyan)
            "DOCUMENT" -> requireContext().getColor(R.color.md_theme_light_tertiary)
            "EVENT" -> requireContext().getColor(R.color.md_theme_light_secondary)
            else -> requireContext().getColor(R.color.md_theme_light_primary)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
