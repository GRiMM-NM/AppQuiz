package fr.epf.sni2.quiz


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.RadioButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign



data class Question(
    val text: String,
    val choix: List<String>,
    val correctIndex: Int,
    val explication: String
)

val questions = listOf(
    Question(
        text = "Quelle planète est la plus proche du Soleil ?",
        choix = listOf("Mercure", "Venus","Mars"),
        correctIndex = 0,
        explication = "Mercure orbite à environ 58 millions de km du Soleil. " + "Venus est la deuxième planète, et Mars la quatrième."
    ),
    Question(
        text = "Combien de temps la lumière du Soleil met-elle pour atteindre la Terre ?",
        choix = listOf("Environ 8 secondes", "Environ 8 minutes", "Environ 8 heures"),
        correctIndex = 1,
        explication = "La lumière parcourt 300 000 km/s. Les 150 millioins de km qui nous séparent du Soleil sont donc franchis en un peu plus de 8 minutes."
    ),
    Question(
        text = "Quelle est la plus grande planete du système solaire ?",
        choix = listOf("Jupiter", "Saturne", "Neptune"),
        correctIndex = 0,
        explication = "Jupiter est une géante gazeuse : son diamètre est d'environ 11 fois celui de la Terre, et elle pourrait contenir plus de 1 300 Terres."
    ),
    Question(
        text = "Quelle planète est surnommée « la planète rouge » ?",
        choix = listOf("Mercure", "Venus", "Mars"),
        correctIndex = 2,
        explication = "Le sol de Mars est riche en oxyde de fer (de la rouille) ce qui lui donne sa teinte rougeâtre."
    ),
    Question(
        text = "Comment s'appelle la galaxie dans laquelle se trouve notre système solaire ?",
        choix = listOf("Andromède", "La Voie lactée", "L'univers"),
        correctIndex = 1,
        explication = "Notre système solaire se situe dans la Voie lactée, une galaxie spirale barrée. Andromède est sa grande voisine, à environ 2,5 millions d'années-lumière."
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme{
                Scaffold (modifier = Modifier.fillMaxSize()) { innerPadding ->
                    QuizApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}


// Main

@Composable
fun QuizApp(modifier: Modifier = Modifier) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    var validated by rememberSaveable { mutableStateOf(false) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var fin by rememberSaveable { mutableStateOf(false) }

    if(fin){
        EcranResultat(
            score = score,
            total = questions.size,
            modifier = modifier,
            onRepaly = {
                index = 0
                selected = null
                validated = false
                score = 0
                fin =  false
            }
        )
    } else {
        EcranQuestion(
            question = questions[index],
            number = index + 1,
            total = questions.size,
            selected = selected,
            validated = validated,
            modifier = modifier,
            onSelect = { selected = it},
            onValidate = {
                if(selected == questions[index].correctIndex) score++
                validated = true
            },
            onNext = {
                if (index == questions.lastIndex) {
                    fin = true
                } else {
                    index++
                    selected = null
                    validated = false
                }
            }
        )
    }
}


// Ecrans

@Composable
fun EcranResultat(
    score: Int,
    total : Int,
    onRepaly: () -> Unit,
    modifier: Modifier = Modifier
) {
    val message = when {
        score == total -> "Parfait, un vrai astronome !"
        score >= 3 -> "Bien joué, belle culture spatiale !"
        else -> "Continuez à explorer, vous y arriverez !"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Quiz terminé", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))
        Text(
            text = "$score / $total",
            fontSize = 64.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(12.dp))
        Text(message, textAlign = TextAlign.Center, fontSize = 18.sp)
        Spacer(Modifier.height(32.dp))
        Button(onClick = onRepaly) { Text("Rejouer") }
    }

}

@Composable
fun EcranQuestion(
    question: Question,
    number: Int,
    total: Int,
    selected: Int?,
    validated: Boolean,
    onSelect: (Int) -> Unit,
    onValidate: () -> Unit,
    onNext: () ->Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ){
        Text(
            text = "Question $number sur $total",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        LinearProgressIndicator(
            progress = {number/total.toFloat()},
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = question.text,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        question.choix.forEachIndexed { i, choix_unique ->
            ChoixQuestion(
                text = choix_unique,
                isSelected = selected == i,
                isCorrect = i == question.correctIndex,
                validated = validated,
                onClick = { onSelect(i) }
            )
        }

        if(validated) {
            val succes = selected == question.correctIndex
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (succes) "Bonne réponse !" else "Mauvaise réponse",
                        fontWeight = FontWeight.Bold
                    )
                    Text("La bonne réponse était : ${question.choix[question.correctIndex]}")
                    Text(question.explication)
                }
            }
        }

        Spacer(Modifier.weight(1f, fill = false))

        if (!validated) {
            Button(
                onClick = onValidate,
                enabled = selected != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Valider") }
        } else {
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
                Text(if (number == total) "Voir mon score" else "Question suivante")
            }
        }
    }
}

@Composable
fun ChoixQuestion(
    text: String,
    isSelected: Boolean,
    isCorrect: Boolean,
    validated: Boolean,
    onClick: () -> Unit
) {
    val vert = Color(0xFFC8E6C9)
    val rouge = Color(0xFFFFCDD2)

    val container = when{
        validated && isCorrect -> vert
        validated && isSelected -> rouge
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val contenu = when {
        validated && (isCorrect || isSelected) -> Color.Black
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val border = when {
        validated && isCorrect -> BorderStroke(2.dp, Color(0xFF2E7D32))
        validated && isSelected -> BorderStroke(2.dp, Color(0xFFC62828))
        isSelected -> BorderStroke(3.dp, MaterialTheme.colorScheme.primary)
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = container, contentColor = contenu),
        border = border,
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = isSelected,
                enabled = !validated,
                role = Role.RadioButton,
                onClick = onClick
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            RadioButton(selected = isSelected, onClick = null, enabled =  !validated)
            Spacer(Modifier.width(12.dp))
            Text(text, fontSize = 18.sp)
        }
    }
}

