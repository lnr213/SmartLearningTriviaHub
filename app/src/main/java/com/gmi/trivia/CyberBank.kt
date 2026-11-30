package com.gmi.trivia

/**
 * Built-in cybersecurity question bank.
 * Open Trivia DB has no cybersecurity category, so these questions are bundled with the app.
 * They are mixed with the questions downloaded by Volley, and they also act as the
 * offline fallback when the network request fails.
 */
object CyberBank {

    /** Words used to keep only security-related questions from the downloaded Computers category. */
    private val SECURITY_KEYWORDS = listOf(
        "secur", "cyber", "encrypt", "decrypt", "cipher", "crypto", "password", "hack", "virus", "malware",
        "firewall", "phish", "authenticat", "trojan", "worm", "spyware", "ransom", "vpn", "ssl", "tls",
        "https", "hash", "exploit", "attack", "botnet", "ddos", "antivirus", "vulnerab", "breach", "spam",
        "biometric", "captcha", "proxy"
    )

    fun isSecurityRelated(text: String): Boolean {
        val lower = text.lowercase()
        return SECURITY_KEYWORDS.any { lower.contains(it) }
    }

    private class Item(
        val difficulty: Difficulty,
        val text: String,
        val correct: String,
        val wrong: List<String>
    )

    private val bank = listOf(
        Item(Difficulty.EASY,
            "What is phishing?",
            "Tricking people into revealing information using fake emails or websites",
            listOf("Overloading a server with traffic", "Encrypting files for a ransom", "Speeding up a Wi-Fi network")),
        Item(Difficulty.EASY,
            "Which of these is the strongest password?",
            "Gv7!kQ#2mZp\$9xLw",
            listOf("password123", "iloveyou", "12345678")),
        Item(Difficulty.EASY,
            "What does 2FA stand for?",
            "Two-Factor Authentication",
            listOf("Two-File Access", "Twin Firewall Algorithm", "Total Fraud Alert")),
        Item(Difficulty.EASY,
            "Which malware encrypts your files and demands payment to unlock them?",
            "Ransomware",
            listOf("Spyware", "Adware", "Rootkit")),
        Item(Difficulty.EASY,
            "What does a firewall do?",
            "Filters network traffic using security rules",
            listOf("Repairs corrupted files", "Makes the battery last longer", "Compresses large files")),
        Item(Difficulty.MEDIUM,
            "What does the padlock in a browser's HTTPS address bar mean?",
            "Your connection to the site is encrypted",
            listOf("The website is guaranteed to be safe", "The site has no viruses", "The site is owned by a government")),
        Item(Difficulty.EASY,
            "What does a VPN mainly do?",
            "Creates an encrypted tunnel for your internet traffic",
            listOf("Speeds up your processor", "Removes all viruses", "Backs up your phone")),
        Item(Difficulty.MEDIUM,
            "SQL injection is an attack against which part of a system?",
            "The database, through malicious input",
            listOf("The Wi-Fi router", "The phone battery", "The printer driver")),
        Item(Difficulty.EASY,
            "What is social engineering?",
            "Manipulating people into giving up access or information",
            listOf("Building a social media app", "Coding in a team", "Encrypting chat messages")),
        Item(Difficulty.MEDIUM,
            "What is the goal of a DDoS attack?",
            "Flood a service with traffic so it goes offline",
            listOf("Guess a password one letter at a time", "Quietly record keystrokes", "Encrypt a database")),
        Item(Difficulty.EASY,
            "What does a keylogger record?",
            "Everything you type on the keyboard",
            listOf("Your screen brightness", "Your Wi-Fi speed", "Your CPU temperature")),
        Item(Difficulty.MEDIUM,
            "What does the CIA triad in security stand for?",
            "Confidentiality, Integrity, Availability",
            listOf("Control, Identity, Access", "Cryptography, Intrusion, Authentication", "Cloud, Internet, Apps")),
        Item(Difficulty.MEDIUM,
            "What is special about a hash function?",
            "It turns data into a fixed-length digest and cannot easily be reversed",
            listOf("It can always be reversed with the same key", "It makes files bigger", "It only works on images")),
        Item(Difficulty.EASY,
            "What is a Trojan horse in cybersecurity?",
            "Malware disguised as legitimate software",
            listOf("A firewall setting", "A strong password rule", "A type of VPN")),
        Item(Difficulty.MEDIUM,
            "How does a computer worm spread?",
            "By copying itself across networks without user action",
            listOf("Only when you print a document", "Only through USB keyboards", "By changing the screen colour")),
        Item(Difficulty.HARD,
            "What is a zero-day vulnerability?",
            "A flaw unknown to the vendor that has no patch yet",
            listOf("A password that expires in a day", "A virus that only runs at midnight", "A free trial that lasts 0 days")),
        Item(Difficulty.EASY,
            "Why is public Wi-Fi risky?",
            "Attackers may intercept the traffic on it",
            listOf("It drains your battery faster", "It deletes your photos", "It makes your screen dim")),
        Item(Difficulty.EASY,
            "What is the best way to protect against known software vulnerabilities?",
            "Install security updates and patches promptly",
            listOf("Turn off the antivirus", "Reuse the same password everywhere", "Ignore update notifications")),
        Item(Difficulty.EASY,
            "What does a password manager do?",
            "Stores unique, strong passwords in an encrypted vault",
            listOf("Makes you remember one password only", "Shares your passwords with friends", "Deletes old emails")),
        Item(Difficulty.MEDIUM,
            "What is a brute-force attack?",
            "Trying many password combinations until one works",
            listOf("Stealing a phone from a bag", "Sending a fake invoice", "Overheating a server")),
        Item(Difficulty.EASY,
            "What is encryption?",
            "Scrambling data into unreadable ciphertext that needs a key to read",
            listOf("Deleting data permanently", "Compressing a file to save space", "Copying data to a USB drive")),
        Item(Difficulty.MEDIUM,
            "What is a man-in-the-middle attack?",
            "An attacker secretly intercepts communication between two parties",
            listOf("A hacker who works inside the IT office", "A pop-up advert", "A forgotten password reset")),
        Item(Difficulty.MEDIUM,
            "What is spear phishing?",
            "A phishing attack aimed at a specific person or group",
            listOf("Mass spam sent to random addresses", "A fishing game app", "A type of firewall")),
        Item(Difficulty.HARD,
            "What does the principle of least privilege mean?",
            "Users get only the access they need to do their job",
            listOf("Everyone shares one admin account", "Admins have no passwords", "Guests can edit any file")),
        Item(Difficulty.HARD,
            "Which of these is \"something you have\" in multi-factor authentication?",
            "A hardware security key",
            listOf("Your password", "Your fingerprint", "Your mother's maiden name")),
        Item(Difficulty.MEDIUM,
            "What does the 3-2-1 backup rule suggest?",
            "3 copies of data, on 2 types of media, with 1 stored off-site",
            listOf("3 passwords, 2 emails, 1 phone", "3 firewalls, 2 routers, 1 modem", "Back up 3 times a day for 2 days a week")),
        Item(Difficulty.HARD,
            "In a security exercise, what does the red team do?",
            "Simulates attackers to test the defences",
            listOf("Writes the company policies", "Monitors the printers", "Handles customer complaints")),
        Item(Difficulty.EASY,
            "You get an unexpected email attachment from someone you don't know. What should you do?",
            "Don't open it; delete it or report it as suspicious",
            listOf("Open it quickly to check", "Forward it to all your friends", "Reply with your password")),
        Item(Difficulty.MEDIUM,
            "What is a CAPTCHA mainly used for?",
            "Telling humans apart from automated bots",
            listOf("Encrypting passwords", "Scanning for viruses", "Blocking pop-up adverts")),
        Item(Difficulty.MEDIUM,
            "Which type of encryption uses the same key to encrypt and decrypt?",
            "Symmetric encryption",
            listOf("Asymmetric encryption", "Hashing", "Steganography")),
        Item(Difficulty.HARD,
            "In public-key cryptography, which key do you use to decrypt a message sent to you?",
            "Your private key",
            listOf("Your public key", "The sender's private key", "A shared password")),
        Item(Difficulty.HARD,
            "What is salting in password storage?",
            "Adding random data to a password before hashing it",
            listOf("Encrypting the password with two keys", "Writing the password on paper", "Adding more characters to the login form")),
        Item(Difficulty.MEDIUM,
            "What does a digital signature provide?",
            "Proof of who sent a message and that it was not altered",
            listOf("Faster downloads", "File compression", "Complete anonymity")),
        Item(Difficulty.HARD,
            "What is the purpose of a DMZ in network security?",
            "A buffer zone that exposes public services while protecting the internal network",
            listOf("A backup server room", "A list of blocked websites", "A password reset portal")),
        Item(Difficulty.MEDIUM,
            "Which protocol replaced SSL for securing web traffic?",
            "TLS",
            listOf("FTP", "SMTP", "DHCP")),
        Item(Difficulty.MEDIUM,
            "What is a botnet?",
            "A network of infected devices controlled by an attacker",
            listOf("A group of friendly chat bots", "A fast Wi-Fi mesh", "A type of firewall rule")),
        Item(Difficulty.HARD,
            "What is cross-site scripting (XSS)?",
            "Injecting malicious scripts into web pages that other users view",
            listOf("Flooding a server with requests", "Cracking a Wi-Fi password", "Stealing a physical server")),
        Item(Difficulty.MEDIUM,
            "What is vishing?",
            "Phishing carried out through voice phone calls",
            listOf("Phishing through SMS text messages", "Phishing that only uses fake websites", "A virus that spreads in video files")),
        Item(Difficulty.MEDIUM,
            "What is the safest way to dispose of an old hard drive holding sensitive data?",
            "Securely wipe it or physically destroy it",
            listOf("Delete the files and empty the recycle bin", "Do a quick format", "Give it away as it is")),
        Item(Difficulty.MEDIUM,
            "Which port does HTTPS use by default?",
            "443",
            listOf("80", "21", "25")),
        Item(Difficulty.HARD,
            "What does an intrusion detection system (IDS) do?",
            "Monitors activity for suspicious behaviour and raises alerts",
            listOf("Blocks every inbound connection", "Encrypts the hard disk", "Stores user passwords")),
        Item(Difficulty.EASY,
            "What is shoulder surfing?",
            "Spying on someone's screen or keyboard to steal information",
            listOf("Hacking through a water-cooled server", "Sharing a Wi-Fi hotspot", "Scanning a barcode"))
    )

    /**
     * Returns [count] random questions with shuffled answer options.
     * Prefers questions of the requested [difficulty]; if there are not enough it tops up
     * with the other levels so the quiz is always full.
     */
    fun pick(count: Int, difficulty: Difficulty, label: String): ArrayList<Question> {
        val chosen = ArrayList<Item>()
        if (difficulty == Difficulty.MIXED) {
            chosen.addAll(bank.shuffled().take(count))
        } else {
            chosen.addAll(bank.filter { it.difficulty == difficulty }.shuffled().take(count))
            if (chosen.size < count) {
                chosen.addAll(bank.filter { it !in chosen }.shuffled().take(count - chosen.size))
            }
        }

        val result = ArrayList<Question>()
        for (item in chosen) {
            val options = ArrayList<String>(item.wrong)
            options.add(item.correct)
            options.shuffle()
            result.add(Question(item.text, item.correct, options, label))
        }
        return result
    }
}
