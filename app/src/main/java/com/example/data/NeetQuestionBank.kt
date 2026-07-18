package com.example.data

data class NeetQuestion(
    val id: Int,
    val subject: String,
    val chapter: String,
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: Char, // 'A', 'B', 'C', 'D'
    val explanation: String,
    val isPyq: Boolean = true,
    val pyqYear: String = "NEET 2023"
)

object NeetQuestionBank {
    val questions = listOf(
        // --- BIOLOGY ---
        NeetQuestion(
            id = 1,
            subject = "Biology",
            chapter = "Human Physiology",
            questionText = "Which of the following is correct with respect to the blood flow inside the human heart? (NEET 2021)",
            optionA = "Deoxygenated blood enters left atrium from vena cava",
            optionB = "Oxygenated blood from lungs enters left atrium via pulmonary veins",
            optionC = "The tricuspid valve guards opening between left atrium and left ventricle",
            optionD = "Blood flows from right ventricle to aorta",
            correctAnswer = 'B',
            explanation = "According to NCERT Biology Chapter 18 (Body Fluids and Circulation), oxygenated blood from the lungs enters the left atrium via four pulmonary veins. The tricuspid valve guards the right atrioventricular opening, and blood from the right ventricle goes to the pulmonary artery, not aorta.",
            pyqYear = "NEET 2021"
        ),
        NeetQuestion(
            id = 2,
            subject = "Biology",
            chapter = "Human Physiology",
            questionText = "Which of the following cells of the stomach secrete hydrochloric acid and intrinsic factor? (NEET 2022)",
            optionA = "Peptic cells",
            optionB = "Goblet cells",
            optionC = "Parietal (Oxyntic) cells",
            optionD = "Chief cells",
            correctAnswer = 'C',
            explanation = "NCERT Biology Chapter 16 (Digestion and Absorption): Oxyntic or Parietal cells secrete HCl and Intrinsic Factor (essential for absorption of vitamin B12). Peptic/Chief cells secrete Pepsinogen.",
            pyqYear = "NEET 2022"
        ),
        NeetQuestion(
            id = 3,
            subject = "Biology",
            chapter = "Genetics and Evolution",
            questionText = "What is the genetic ratio of a dihybrid cross according to Mendel's laws? (NEET 2020)",
            optionA = "3 : 1",
            optionB = "9 : 3 : 3 : 1",
            optionC = "1 : 2 : 1",
            optionD = "9 : 7",
            correctAnswer = 'B',
            explanation = "NCERT Biology Chapter 5 (Principles of Inheritance and Variation): The phenotypic ratio of Mendel's dihybrid cross is 9:3:3:1 (Round Yellow, Round Green, Wrinkled Yellow, Wrinkled Green).",
            pyqYear = "NEET 2020"
        ),
        NeetQuestion(
            id = 4,
            subject = "Biology",
            chapter = "Genetics and Evolution",
            questionText = "The process of translation refers to: (NEET 2023)",
            optionA = "Synthesis of RNA from DNA template",
            optionB = "Polymerisation of amino acids to form a polypeptide based on mRNA",
            optionC = "Synthesis of DNA from RNA template",
            optionD = "Splicing of introns from heterogenous nuclear RNA",
            correctAnswer = 'B',
            explanation = "NCERT Biology Chapter 6 (Molecular Basis of Inheritance): Translation is the process of polymerisation of amino acids to form a polypeptide, directed by the sequence of codons in mRNA.",
            pyqYear = "NEET 2023"
        ),
        NeetQuestion(
            id = 5,
            subject = "Biology",
            chapter = "Cell Structure and Function",
            questionText = "Which cell organelle is responsible for synthesizing lipids and steroid hormones? (NEET 2021)",
            optionA = "Rough Endoplasmic Reticulum",
            optionB = "Smooth Endoplasmic Reticulum",
            optionC = "Golgi Apparatus",
            optionD = "Lysosomes",
            correctAnswer = 'B',
            explanation = "NCERT Biology Chapter 8 (Cell: The Unit of Life): In animal cells, lipids and lipid-like steroidal hormones are synthesized in the Smooth Endoplasmic Reticulum (SER). Rough Endoplasmic Reticulum (RER) is actively involved in protein synthesis.",
            pyqYear = "NEET 2021"
        ),

        // --- PHYSICS ---
        NeetQuestion(
            id = 6,
            subject = "Physics",
            chapter = "Electrostatics",
            questionText = "Two point charges A and B, having charges +q and -q respectively, are placed at certain distance apart and force acting between them is F. If 25% charge of A is transferred to B, then force between the charges becomes: (NEET 2019)",
            optionA = "F",
            optionB = "9F / 16",
            optionC = "16F / 9",
            optionD = "4F / 3",
            correctAnswer = 'B',
            explanation = "Initially F = k * q^2 / r^2. If 25% (q/4) of A is transferred to B, charge on A becomes 3q/4 and charge on B becomes -q + q/4 = -3q/4. The new force F' = k * (3q/4) * (3q/4) / r^2 = 9/16 * (k * q^2 / r^2) = 9F/16.",
            pyqYear = "NEET 2019"
        ),
        NeetQuestion(
            id = 7,
            subject = "Physics",
            chapter = "Electrostatics",
            questionText = "A parallel plate capacitor having cross-sectional area A and separation d has capacitance C. If a dielectric slab of dielectric constant K = 4 is inserted filling half of the separation distance, what is the new capacitance? (NEET 2022)",
            optionA = "4 C",
            optionB = "1.6 C",
            optionC = "2.5 C",
            optionD = "1.8 C",
            correctAnswer = 'B',
            explanation = "The arrangement acts as two capacitors in series: C1 with air of thickness d/2 (C1 = 2*epsilon0*A/d = 2C) and C2 with dielectric K=4 of thickness d/2 (C2 = K*2*epsilon0*A/d = 8C). Total capacitance C' = (C1*C2)/(C1+C2) = (2C * 8C)/(2C + 8C) = 16C^2 / 10C = 1.6C.",
            pyqYear = "NEET 2022"
        ),
        NeetQuestion(
            id = 8,
            subject = "Physics",
            chapter = "Current Electricity",
            questionText = "The resistance of a wire is R ohm. If it is melted and stretched to n times its original length, its new resistance will be: (NEET 2017)",
            optionA = "n * R",
            optionB = "R / n",
            optionC = "n^2 * R",
            optionD = "R / n^2",
            correctAnswer = 'C',
            explanation = "When a wire is stretched to n times, its length l' = n*l. Since volume V is constant (V = A*l = A'*l'), area A' = A/n. Resistance R = rho * l / A. New resistance R' = rho * l' / A' = rho * (n*l) / (A/n) = n^2 * (rho * l / A) = n^2 * R.",
            pyqYear = "NEET 2017"
        ),
        NeetQuestion(
            id = 9,
            subject = "Physics",
            chapter = "Ray Optics and Optical Instruments",
            questionText = "A biconvex lens has a focal length of 20 cm. If it is cut into two equal halves along its principal axis, the focal length of each half will be: (NEET 2020)",
            optionA = "20 cm",
            optionB = "10 cm",
            optionC = "40 cm",
            optionD = "Infinite",
            correctAnswer = 'A',
            explanation = "Cutting a lens along its principal axis (horizontally) does not change the curvature radii R1 and R2 of the lens surfaces, nor does it change the refractive index. Therefore, by Lens Maker's Formula, the focal length remains completely unchanged at 20 cm (only the aperture area and intensity are halved).",
            pyqYear = "NEET 2020"
        ),

        // --- CHEMISTRY ---
        NeetQuestion(
            id = 10,
            subject = "Chemistry",
            chapter = "Electrochemistry",
            questionText = "The limiting molar conductivity of a weak electrolyte like acetic acid (CH3COOH) can be calculated by: (NEET 2021)",
            optionA = "Extrapolating the graph of molar conductivity vs square root of concentration to zero concentration",
            optionB = "Applying Kohlrausch's law of independent migration of ions",
            optionC = "Measuring conductance of extremely concentrated solutions",
            optionD = "Using Faraday's second law of electrolysis",
            correctAnswer = 'B',
            explanation = "NCERT Chemistry Chapter 3 (Electrochemistry): Molar conductivity of weak electrolytes increases steeply at lower concentrations and cannot be obtained by extrapolation to zero concentration. Kohlrausch's Law is used: Lambda0(CH3COOH) = Lambda0(CH3COO-) + Lambda0(H+).",
            pyqYear = "NEET 2021"
        ),
        NeetQuestion(
            id = 11,
            subject = "Chemistry",
            chapter = "Electrochemistry",
            questionText = "During the electrolysis of molten sodium chloride, the product obtained at the cathode is: (NEET 2022)",
            optionA = "Chlorine gas",
            optionB = "Sodium metal",
            optionC = "Oxygen gas",
            optionD = "Hydrogen gas",
            correctAnswer = 'B',
            explanation = "In molten NaCl, the only ions present are Na+ and Cl-. At the cathode, Na+ ions are reduced to form metallic sodium: Na+ + e- -> Na (s). Chlorine gas is evolved at the anode.",
            pyqYear = "NEET 2022"
        ),
        NeetQuestion(
            id = 12,
            subject = "Chemistry",
            chapter = "Alcohols Phenols and Ethers",
            questionText = "When phenol is treated with chloroform and aqueous sodium hydroxide, which functional group is introduced into the benzene ring? (NEET 2019)",
            optionA = "-COOH (Carboxylic acid)",
            optionB = "-CHO (Aldehyde)",
            optionC = "-COCH3 (Methyl ketone)",
            optionD = "-NH2 (Amine)",
            correctAnswer = 'B',
            explanation = "This is the Reimer-Tiemann reaction. Treatment of phenol with chloroform and sodium hydroxide introduces an aldehyde group (-CHO) at the ortho position of the benzene ring, forming salicylaldehyde.",
            pyqYear = "NEET 2019"
        )
    )

    fun getQuestionsFor(subject: String, chapters: List<String>, difficulty: String): List<NeetQuestion> {
        val filtered = questions.filter { 
            it.subject.lowercase() == subject.lowercase() && 
            (chapters.isEmpty() || chapters.contains(it.chapter))
        }
        return if (filtered.isEmpty()) {
            // Fallback: return any question of this subject
            questions.filter { it.subject.lowercase() == subject.lowercase() }
        } else {
            filtered
        }
    }
}
