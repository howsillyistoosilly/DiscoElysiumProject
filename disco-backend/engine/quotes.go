package engine

type SkillData struct {
	Name      string
	Quote     string
	AssetPath string
}

func InitDiscoElysiumQuotes() map[string]string {
	return map[string]string{
		// --- INTELLECT ---
		"logic":             `Do it for the picture puzzle. Put it all together. Solve the world. One conversation at a time.`,
		"encyclopedia":      `Your mangled brain would like you to know that there is a boxer called Contact Mike.`,
		"rhetoric":          `Not at all. Complaining about other communists is one of the most important parts of being a communist.`,
		"drama":             `She thinks you are an idiot, sire.`,
		"conceptualization": `It's death, but for the Universe? Oh, we're contemplating the living shit out of this.`,
		"visual_calculus":   `The man does not know the bullet has entered his brain. He never will. Death comes faster than the realization.`,

		// --- PSYCHE ---
		"volition":        `No. This is somewhere to be. This is all you have, but it's still something. Streets and sodium lights. The sky, the world. You're still alive.`,
		"inland_empire":   `This is a man with a lot of past, but little present. And almost no future.`,
		"empathy":         `This is a very, very sad man who has just seen something that's made him forget his sadness.`,
		"authority":       `And you? Is it an honour to work with you? Don't ask him, ask yourself.`,
		"suggestion":      `This was not about failure or success. This was always going to be horror. I should not have suggested it, and you should not have listened to me.`,
		"esprit_de_corps": `If an assault were launched on this building right now, if the windows came crashing down and the whole world descended upon you, this man would hurl himself in death's way to save you.`,

		// --- PHYSIQUE ---
		"endurance":           `Organisation hasn't exactly been your strong suit, historically speaking...`,
		"pain_threshold":      `There's tenderness in the carabineer's look. Tenderness that's curdled into pain or something darker. Even worse, a love aborted and smothered, stamped beneath his brilliant boot heel.`,
		"physical_instrument": `Cold and heavy, like truth. You feel like you're reunited with truth once more.`,
		"electrochemistry":    `The funk soul brother at the back of his head has gone dark. Forever.`,
		"shivers":             `I am a fragment of the world spirit, the genius loci of Revachol. My heart is the wind corridor. The bottom of my air is red. I have a hundred thousand luminous arms.`,
		"half_light":          `Never forget: The whole world's a wooden house and you're a goddamn flamethrower.`,

		// --- MOTORICS ---
		"hand_eye_coordination": `You have it in the nerve endings in your hand. You just need to dig into your muscle memory.`,
		"perception":            `There is a radio in the distance. A radio of the world. Playing sounds: Good morning, Elysium. Soon you will return to the world.`,
		"reaction_speed":        `It's not easy. He has 0.6 seconds to do so. He won't make it. You're on your own.`,
		"savoir_faire":          `Let not failure ensnare you any further, beautiful pixie girl! Be an acrobat! A prancing faerie queen!`,
		"interfacing":           `Your fingers waste no time closing around the handle. Clutch disengaged. Release the handle, clutch drops, right foot yearns for the familiar touch of the accelerator pedal. You have synced with the machine's mechanical circulation.`,
		"composure":             `He's incapable of blushing, but if he weren't, he'd blush.`,

		// --- SPECIAL CHECKS ---
		"snake_eyes": `All will collapse on itself. The world will disappear into a single grain of blackness. All sound will be muted. All life will scream.`,
		"boxcars":    `In honour of your will, lieutenant-yefreitor. That you kept from falling apart, in the face of sheer terror. Day after day. Second by second.`,
	}
}

func GetAllSkills() []SkillData {
	quotes := InitDiscoElysiumQuotes()
	skills := []SkillData{
		{Name: "LOGIC", Quote: quotes["logic"], AssetPath: "Intellect/Logic.jpg"},
		{Name: "ENCYCLOPEDIA", Quote: quotes["encyclopedia"], AssetPath: "Intellect/Encyclopedia.jpg"},
		{Name: "RHETORIC", Quote: quotes["rhetoric"], AssetPath: "Intellect/Rhetoric.jpg"},
		{Name: "DRAMA", Quote: quotes["drama"], AssetPath: "Intellect/Drama.jpg"},
		{Name: "CONCEPTUALIZATION", Quote: quotes["conceptualization"], AssetPath: "Intellect/Conceptualization.jpg"},
		{Name: "VISUAL CALCULUS", Quote: quotes["visual_calculus"], AssetPath: "Intellect/Visual_Calculus.jpg"},
		{Name: "VOLITION", Quote: quotes["volition"], AssetPath: "Psyche/Volition.jpg"},
		{Name: "INLAND EMPIRE", Quote: quotes["inland_empire"], AssetPath: "Psyche/Inland_Empire.jpg"},
		{Name: "EMPATHY", Quote: quotes["empathy"], AssetPath: "Psyche/Empathy.jpg"},
		{Name: "AUTHORITY", Quote: quotes["authority"], AssetPath: "Psyche/Authority.jpg"},
		{Name: "SUGGESTION", Quote: quotes["suggestion"], AssetPath: "Psyche/Suggestion.jpg"},
		{Name: "ESPRIT DE CORPS", Quote: quotes["esprit_de_corps"], AssetPath: "Psyche/Espirit_De_Corps.jpg"},
		{Name: "ENDURANCE", Quote: quotes["endurance"], AssetPath: "Physique/Endurance.jpg"},
		{Name: "PAIN THRESHOLD", Quote: quotes["pain_threshold"], AssetPath: "Physique/Pain_Threshold.jpg"},
		{Name: "PHYSICAL INSTRUMENT", Quote: quotes["physical_instrument"], AssetPath: "Physique/Physical_Instrument.jpg"},
		{Name: "ELECTROCHEMISTRY", Quote: quotes["electrochemistry"], AssetPath: "Physique/Electrochemistry.jpg"},
		{Name: "SHIVERS", Quote: quotes["shivers"], AssetPath: "Physique/Shivers.jpg"},
		{Name: "HALF LIGHT", Quote: quotes["half_light"], AssetPath: "Physique/Half_Light.jpg"},
		{Name: "HAND/EYE COORDINATION", Quote: quotes["hand_eye_coordination"], AssetPath: "Motorics/Hand_Eye_Coordination.jpg"},
		{Name: "PERCEPTION", Quote: quotes["perception"], AssetPath: "Motorics/Perception.jpg"},
		{Name: "REACTION SPEED", Quote: quotes["reaction_speed"], AssetPath: "Motorics/Reaction_Speed.jpg"},
		{Name: "SAVOIR FAIRE", Quote: quotes["savoir_faire"], AssetPath: "Motorics/Savoir_Faire.jpg"},
		{Name: "INTERFACING", Quote: quotes["interfacing"], AssetPath: "Motorics/Interfacing.jpg"},
		{Name: "COMPOSURE", Quote: quotes["composure"], AssetPath: "Motorics/Composure.jpg"},
	}
	return skills
}
