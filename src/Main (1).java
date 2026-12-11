import java.util.Locale;
import java.util.Scanner;

/**
 * HOSTILE TAKEOVER: HIVE-ZERO
 * A choice-driven, terminal sci-fi horror game. Compile with: javac Main.java
 */
public class Main {
    private static final Scanner INPUT = new Scanner(System.in);

    private static class Game {
        String director;
        int health = 100;
        int evidence = 0;
        int trust = 0;
        int alarms = 0;
        int crewSaved = 0;
        boolean hasKey = false;
        boolean hasVossRecording = false;
        boolean hasSample = false;
        boolean knowsTruth = false;
        boolean alive = true;

        void hurt(int amount, String reason) {
            health = Math.max(0, health - amount);
            say(reason + " (-" + amount + " suit integrity; now " + health + ")");
            if (health == 0) {
                alive = false;
                say("Your suit seals with a final hiss. The station keeps moving without you.");
            }
        }

        void heal(int amount, String reason) {
            int before = health;
            health = Math.min(100, health + amount);
            say(reason + " (+" + (health - before) + " suit integrity; now " + health + ")");
        }
    }

    public static void main(String[] args) {
        title();
        String name = ask("Director, what name should appear on your clearance? ");
        if (name.isEmpty()) name = "Wesker";
        Game g = new Game();
        g.director = name;
        prologue(g);
        airlock(g);
        if (g.alive) atrium(g);
        if (g.alive) archive(g);
        if (g.alive) core(g);
        ending(g);
        INPUT.close();
    }

    private static void title() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                 HOSTILE TAKEOVER: HIVE-ZERO                 ║");
        System.out.println("║                     ORBITAL HORROR, 2089                    ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println("A choice-driven story. Type the number of an option and press Enter.");
    }

    private static void prologue(Game g) {
        scene("PROLOGUE // THE BOARD'S VERSION");
        say("For eleven years, Hive-Zero orbited Earth and called itself a laboratory.");
        say("Its real product was a promise: Ouroboros-X could make damaged cells grow back.");
        say("The first human trial did grow back. It grew back wrong.");
        say("Dr. Alexander Voss ordered the project destroyed. The board rejected his request, then branded him a saboteur.");
        say("Now you, " + g.director + ", have been sent to recover the research before the station's purge burns it away.");
        say("Your extraction team is already aboard. The board's last instruction is still on your wrist display:");
        say("\"Secure the asset. Personnel are not assets.\"");
        say("A second message appears, unsigned: \"If you can hear this, don't let them take the sample. —V\"");
        g.knowsTruth = choose("Which message do you trust for now?",
                "The board paid for this mission. Follow its orders.",
                "The unsigned warning. Find out what happened first.") == 2;
        if (g.knowsTruth) g.trust++;
    }

    private static void airlock(Game g) {
        scene("CHAPTER 1 // THE AIRLOCK");
        say("The station's outer hatch turns slowly beyond the shuttle glass. A red Umbrella emblem drifts past, scored by something on the inside.");
        say("HUNK (comms): \"The hatch is sealed. I can cut it, but the pressure wave may wake the whole station. Your call.\"");
        int c = choose("How do you get in?",
                "Use the terminal. The log lists the batch code as STRAIN-1998.",
                "Order HUNK to cut through. Save time, accept the noise.",
                "Search the maintenance locker for an emergency override.");
        if (c == 1) {
            String code = ask("Enter the four-digit batch code: ");
            if (code.equals("1998")) {
                say("The hatch opens without a sound. A hidden transfer log downloads with it: the board scheduled a shipment before the alleged outbreak.");
                g.evidence++;
            } else {
                say("The terminal rejects the code. A sterilization jet scorches your suit, and the alarm begins counting upward.");
                g.hurt(20, "Hot gas washes the lock");
                g.alarms++;
            }
        } else if (c == 2) {
            say("HUNK cuts the hinge. The hatch gives way, and something in the station answers with a metallic impact.");
            g.alarms += 2;
            g.trust++;
        } else {
            say("You find a pressure key wedged behind a coolant panel. The manual hatch opens, but a sharp edge catches your glove.");
            g.hasKey = true;
            g.hurt(8, "A torn glove triggers an emergency seal");
        }
        status(g);
    }

    private static void atrium(Game g) {
        scene("CHAPTER 2 // THE CRYO-ATRIUM");
        say("Cryo pods hang in a cathedral of blue light. One is open. Its occupant has left a dark handprint on the glass.");
        say("A huge shape moves behind the lift doors. A voice crackles from a wall speaker: \"Director? If you're there, don't shoot. I'm Mara Chen, station medic.\"");
        say("The lift control is across the atrium. Between you and it: a broken nitrogen pipe, a narrow service duct, and the person on the speaker.");
        int c = choose("Choose your route.",
                "Rupture the nitrogen line to freeze whatever is in the lift.",
                "Take the service duct and leave the speaker unanswered.",
                "Find Mara and help her reach the lift with you.");
        if (c == 1) {
            say("You turn the valve. Ice blooms across the lift doors. The shape stops moving, but the blast cracks a pod behind you.");
            g.hasKey = true;
            g.evidence++;
            g.hurt(18, "Shards of cryo-glass strike your shoulder");
            say("A security keycard is frozen into the creature's restraint harness. You take it.");
        } else if (c == 2) {
            say("The duct is tight and warm. Halfway through, a maintenance drone wakes and clips your leg before you kick it away.");
            g.hurt(12, "The drone's cutting arm catches your suit");
            if (g.alarms > 1) {
                say("The drone's camera uploads your face to station security. The board's extraction team now knows where you are.");
                g.alarms++;
            }
            g.evidence++;
            say("Behind a loose panel you find a patient manifest: the experiment began with terminally ill volunteers. No names are listed, only shareholder codes.");
        } else {
            say("Mara opens a pressure door from the other side. She is exhausted, but she refuses to leave the remaining crew in cold storage.");
            g.crewSaved++;
            g.trust += 2;
            g.heal(10, "Mara patches the leak in your suit");
            say("She gives you a security keycard and a warning: \"Voss isn't trying to escape. He's trying to make sure nobody can sell this.\"");
            g.hasKey = true;
            g.knowsTruth = true;
        }
        status(g);
    }

    private static void archive(Game g) {
        if (!g.alive) return;
        scene("CHAPTER 3 // THE BLACK ARCHIVE");
        say("The lift opens on a dark records wing. The station's purge has begun: one floor at a time, the lights go out behind you.");
        say("A sealed office contains Voss's personal recorder. Beside it, a terminal is still connected to the corporate uplink.");
        int c = choose("You have time for one action before the purge reaches this floor.",
                "Copy the trial files and shipment orders. Preserve proof.",
                "Transmit the recorder to the board. Keep your mission clean.",
                "Use the uplink to call the crew and warn them about the purge.");
        if (c == 1) {
            say("The files reveal that the board knew the strain was mutating. The shipment was not a cure rollout; it was a live market test.");
            g.evidence += 2;
            g.knowsTruth = true;
            g.hasVossRecording = true;
            say("Voss's recording is attached: \"I locked the samples away because I know what a board does when the numbers look good.\"");
        } else if (c == 2) {
            say("The board replies at once: \"Excellent. Secure the sample and await extraction.\" The message is too fast to have come from Earth.");
            g.alarms++;
            if (g.hasKey) say("Your keycard gives you access to a private memo: the extraction team has orders to leave no witnesses.");
        } else {
            if (g.crewSaved > 0) {
                say("Mara answers. The crew moves toward the shuttle, carrying the station's patient list with them.");
                g.crewSaved++;
                g.trust++;
            } else {
                say("No one answers. You still upload the evacuation route, and a few distant suit beacons begin moving.");
                g.crewSaved++;
                g.trust++;
            }
            g.hurt(10, "The purge door seals as you slip through");
        }
        status(g);
    }

    private static void core(Game g) {
        if (!g.alive) return;
        scene("CHAPTER 4 // THE CONTAINMENT CORE");
        say("Ouroboros-X hangs in a glass column, pulsing like a second heart. The purge timer reads 04:12.");
        say("Voss stands at the far console. He looks older than the recordings. Behind him, the sample's reflection moves a fraction of a second late.");
        say("VOSS: \"You came for the company. I came here to stop it becoming a product. Tell me what you're going to do.\"");
        int c = choose("The decision will shape who gets out and what reaches Earth.",
                "Take the master sample. The board can decide what it becomes.",
                "Destroy the sample and publish the evidence.",
                "Ask Voss to help you save the crew and isolate the strain.");
        if (c == 1) {
            if (g.hasKey) {
                say("Your keycard opens the column. The sample is cold in your hand. Voss doesn't try to stop you; that is somehow worse.");
                g.hasSample = true;
            } else {
                say("The console demands a harmonic override. You align the cooling coils by ear as the column shakes.");
                int guess = number("Choose a frequency from 1 to 5: ", 1, 5);
                int target = 3;
                if (Math.abs(guess - target) <= 1) {
                    say("The coils settle. You recover a sealed sample, but the console records your identity.");
                    g.hasSample = true;
                } else {
                    say("The coils slip out of phase. The glass fractures; you grab a damaged vial as the shockwave throws you back.");
                    g.hasSample = true;
                    g.hurt(30, "The containment shockwave");
                    g.alarms++;
                }
            }
            g.alarms++;
        } else if (c == 2) {
            if (g.evidence >= 2 || g.hasVossRecording) {
                say("You attach Voss's recording and the trial files to the public emergency channel. The board cannot erase a signal already received on Earth.");
                g.evidence += 2;
                g.hasVossRecording = true;
            } else {
                say("You open the purge controls, but the board's encryption blocks the command. You can still break the sample column manually.");
                g.hurt(18, "The emergency lock burns through your gloves");
                g.evidence++;
            }
            say("Voss joins you at the console. Together, you route the purge into the core. The sample disappears in white light.");
            g.hasSample = false;
            g.trust += 2;
        } else {
            say("Voss studies you, then keys in a sequence from memory. You isolate the sample in a shielded canister and open the crew's route to the shuttle.");
            g.hasSample = true;
            g.crewSaved++;
            g.trust += 2;
            g.evidence++;
            g.heal(10, "Voss seals your damaged suit with a lab patch");
            if (g.evidence >= 2) {
                say("He hands you his recorder. \"If this gets out, don't let them call it an accident.\"");
                g.hasVossRecording = true;
            }
        }
        status(g);
    }

    private static void ending(Game g) {
        scene("FINAL CHAPTER // THE LAST SHUTTLE");
        if (!g.alive) {
            say("The shuttle leaves without its director. Umbrella calls the mission a success and buries your name in a casualty report.");
            say("ENDING: THE COST OF DOING BUSINESS");
            return;
        }
        say("The shuttle waits at the umbilical dock. Behind you, Hive-Zero's lights blink out one by one.");
        if (g.hasSample && g.hasVossRecording && g.evidence >= 2 && g.crewSaved > 0) {
            say("You board with the isolated sample, Voss's testimony, and survivors who can confirm what happened.");
            say("The story reaches Earth before the board can spin it. The sample goes to an independent lab. The company calls you a traitor; the people you saved call you by your name.");
            say("ENDING: A FUTURE WITHOUT OWNERS");
        } else if (!g.hasSample && g.evidence >= 2) {
            say("The sample is gone, but the evidence is already public. By sunrise, the board is being questioned on live feeds across Earth.");
            say("ENDING: THE TRUTH SURVIVES");
        } else if (g.hasSample && g.alarms < 3) {
            say("You escape with the sample before the station falls silent. The board welcomes you home and asks for the vial.");
            if (g.knowsTruth) say("You understand what they are asking for. You also know the evidence you have may not be enough to stop them.");
            say("ENDING: THE NEW EXECUTIVE");
        } else if (g.hasSample) {
            say("You escape with a damaged sample as the shuttle's warning lights flash. The board calls it a partial recovery. Voss's warning stays with you.");
            say("ENDING: THE HAUNTED ASSET");
        } else {
            say("You escape with the crew, but no sample. Umbrella declares the mission a costly failure. The survivors remember a choice the board will never put in its report.");
            say("ENDING: PEOPLE OVER PROFIT");
        }
        if (g.hasVossRecording && g.evidence >= 2) say("POST-CREDIT TRANSMISSION: A station recorder begins broadcasting again, from somewhere below the sealed core.");
        System.out.println("\nFINAL REPORT | Director: " + g.director + " | Suit: " + g.health + "% | Evidence: " + g.evidence + " | Crew evacuated: " + g.crewSaved);
    }

    private static int choose(String prompt, String... options) {
        System.out.println("\n" + prompt);
        for (int i = 0; i < options.length; i++) System.out.println("  " + (i + 1) + ". " + options[i]);
        while (true) {
            String answer = ask("> ");
            try {
                int choice = Integer.parseInt(answer);
                if (choice >= 1 && choice <= options.length) return choice;
            } catch (NumberFormatException ignored) { }
            say("Choose a number from 1 to " + options.length + ".");
        }
    }

    private static int number(String prompt, int min, int max) {
        while (true) {
            String answer = ask(prompt);
            try {
                int value = Integer.parseInt(answer);
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { }
            say("Enter a whole number from " + min + " to " + max + ".");
        }
    }

    private static String ask(String prompt) {
        System.out.print(prompt);
        return INPUT.nextLine().trim();
    }

    private static void scene(String title) {
        System.out.println("\n\n──────────────────── " + title + " ────────────────────");
    }

    private static void say(String line) {
        System.out.println(line);
    }

    private static void status(Game g) {
        System.out.printf(Locale.ROOT, "\n[SUIT %d%% | EVIDENCE %d | CREW %d | ALARMS %d]\n", g.health, g.evidence, g.crewSaved, g.alarms);
    }
}
