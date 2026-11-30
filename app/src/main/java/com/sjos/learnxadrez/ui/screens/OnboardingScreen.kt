package com.sjos.learnxadrez.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sjos.learnxadrez.ui.theme.AppGradients
import com.sjos.learnxadrez.ui.theme.BrightAzure
import com.sjos.learnxadrez.ui.theme.DeepRoyalNavy
import com.sjos.learnxadrez.ui.theme.IceBlueTint
import com.sjos.learnxadrez.ui.theme.MidnightBlue
import com.sjos.learnxadrez.ui.theme.SkyBlue
import kotlinx.coroutines.launch

private data class OnboardingPage(
  val title: String,
  val description: String,
  val highlightTag: String,
  val icon: ImageVector,
)

private val onboardingPages =
  listOf(
    OnboardingPage(
      title = "Domine as Aberturas Passo a Passo",
      description =
        "Siga uma trilha progressiva do nível Iniciante ao Avançado, entendendo o objetivo real por trás de cada lance.",
      highlightTag = "TEORIA CLARA EM PORTUGUÊS",
      icon = Icons.Rounded.Route,
    ),
    OnboardingPage(
      title = "Memorize com Flash Cards no Tabuleiro",
      description =
        "Pratique cada posição decisiva arrastando ou tocando nas casas. Acertou, ganha pontos; errou, vê a explicação na hora.",
      highlightTag = "APRENDIZADO ATIVO",
      icon = Icons.Rounded.Psychology,
    ),
    OnboardingPage(
      title = "Conduza Linhas até o Xeque-Mate",
      description =
        "Aprenda armadilhas temáticas, evolua seu Rank e acompanhe seu percentual de domínio em cada abertura.",
      highlightTag = "DO BÁSICO AO XEQUE-MATE",
      icon = Icons.Rounded.AutoAwesome,
    ),
  )

@Composable
fun OnboardingScreen(onFinishOnboarding: () -> Unit) {
  val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
  val coroutineScope = rememberCoroutineScope()
  val isLastPage = pagerState.currentPage == onboardingPages.lastIndex

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(AppGradients.VerticalOcean)
        .statusBarsPadding()
        .navigationBarsPadding(),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 560.dp).padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Learn Xadrez",
          style = MaterialTheme.typography.titleLarge,
          color = Color.White,
          fontWeight = FontWeight.Bold,
        )
        TextButton(
          onClick = onFinishOnboarding,
          modifier = Modifier.testTag("onboarding_skip_button"),
        ) {
          Text(
            text = "Pular",
            color = IceBlueTint,
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      HorizontalPager(
        state = pagerState,
        modifier = Modifier.weight(1f).fillMaxWidth(),
      ) { pageIndex ->
        val page = onboardingPages[pageIndex]
        Column(
          modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Box(
            modifier =
              Modifier.size(136.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier.size(96.dp)
                  .clip(CircleShape)
                  .background(AppGradients.DeepToSkyHero),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = page.icon,
                contentDescription = page.title,
                tint = Color.White,
                modifier = Modifier.size(48.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(32.dp))

          Surface(
            color = Color.White.copy(alpha = 0.16f),
            shape = RoundedCornerShape(50),
          ) {
            Text(
              text = page.highlightTag,
              style = MaterialTheme.typography.labelSmall,
              color = SkyBlue,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
          }

          Spacer(modifier = Modifier.height(16.dp))

          Text(
            text = page.title,
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
          )

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = page.description,
            style = MaterialTheme.typography.bodyLarge,
            color = IceBlueTint.copy(alpha = 0.92f),
            textAlign = TextAlign.Center,
          )
        }
      }

      // Page indicators
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        repeat(onboardingPages.size) { index ->
          val selected = pagerState.currentPage == index
          val dotColor by
            animateColorAsState(
              targetValue = if (selected) Color.White else Color.White.copy(alpha = 0.35f),
              label = "onboarding_dot",
            )
          Box(
            modifier =
              Modifier.height(8.dp)
                .width(if (selected) 26.dp else 8.dp)
                .clip(CircleShape)
                .background(dotColor)
          )
        }
      }

      Spacer(modifier = Modifier.height(28.dp))

      Button(
        onClick = {
          if (isLastPage) {
            onFinishOnboarding()
          } else {
            coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
          }
        },
        colors =
          ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = DeepRoyalNavy,
          ),
        shape = RoundedCornerShape(16.dp),
        modifier =
          Modifier.fillMaxWidth()
            .height(54.dp)
            .testTag(if (isLastPage) "onboarding_start_button" else "onboarding_next_button"),
      ) {
        Text(
          text = if (isLastPage) "Começar a estudar" else "Próximo",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = null,
          tint = BrightAzure,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}
