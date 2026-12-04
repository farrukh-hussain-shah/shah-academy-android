package com.shahacademy.app.ui.home.fragments

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseFragment
import com.shahacademy.app.databinding.FragmentPracticeBinding
import com.shahacademy.app.databinding.ItemPracticeToolBinding
import com.shahacademy.app.ui.extensions.haptic
import com.shahacademy.app.ui.extensions.setDebouncedClickListener
import com.shahacademy.app.ui.pastpapers.PastPapersActivity
import com.shahacademy.app.ui.quiz.QuizActivity

class PracticeFragment : BaseFragment<FragmentPracticeBinding>(FragmentPracticeBinding::inflate) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val top = binding.content.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(binding.content) { v, insets ->
            v.updatePadding(top = top + insets.getInsets(WindowInsetsCompat.Type.systemBars()).top)
            insets
        }

        binding.toolPapers.setup(R.drawable.ic_tool_paper, R.string.past_papers, R.string.previous_exam_questions) {
            start<PastPapersActivity>()
        }
        binding.toolMcq.setup(R.drawable.ic_tool_mcq, R.string.mcq_practice, R.string.topic_wise_questions) {
            comingSoon()
        }
        binding.toolMock.setup(R.drawable.ic_tool_timer, R.string.mock_test, R.string.timed_exam_simulation) {
            start<QuizActivity> { putExtra(QuizActivity.EXTRA_TEST_ID, MOCK_TEST_ID) }
        }
    }

    private fun ItemPracticeToolBinding.setup(@DrawableRes icon: Int, @StringRes title: Int, @StringRes subtitle: Int, onClick: () -> Unit) {
        ivIcon.setImageResource(icon)
        tvTitle.setText(title)
        tvSubtitle.setText(subtitle)
        root.setDebouncedClickListener {
            it.haptic()
            onClick()
        }
    }

    override fun onCreateAnimation(transit: Int, enter: Boolean, nextAnim: Int): android.view.animation.Animation? =
        if (nextAnim == 0) null else com.shahacademy.app.ui.home.TabTransition.create(requireContext(), enter)

    private fun comingSoon() = Toast.makeText(requireContext(), R.string.coming_soon, Toast.LENGTH_SHORT).show()

    companion object {
        private const val MOCK_TEST_ID = 9001
    }
}
