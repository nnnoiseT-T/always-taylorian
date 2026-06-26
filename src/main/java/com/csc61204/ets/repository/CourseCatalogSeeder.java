package com.csc61204.ets.repository;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.CourseNumbering;
import com.csc61204.ets.model.SkillDomainCatalog;

import java.util.List;

/** Default course catalog used for database seeding. */
public final class CourseCatalogSeeder {

    private CourseCatalogSeeder() {
    }

    public static Course catalogCourse(
            String domain,
            String skillFocus,
            CourseLevel level,
            String title,
            String description,
            String skillsTaught,
            String learningOutcome
    ) {
        return new Course(
                CourseNumbering.format(domain, skillFocus, level),
                title,
                description,
                domain,
                skillFocus,
                level,
                skillsTaught,
                learningOutcome
        );
    }

    public static List<Course> defaultCatalog() {
        String computing = SkillDomainCatalog.COMPUTING;
        String professional = SkillDomainCatalog.PROFESSIONAL_GROWTH;
        String social = SkillDomainCatalog.SOCIAL_SCIENCE;
        String natural = SkillDomainCatalog.NATURAL_SCIENCE;

        return List.of(
                catalogCourse(
                        computing,
                        "Software Construction",
                        CourseLevel.BEGINNER,
                        "Clean Code for Alumni Developers",
                        "Refresh SOLID principles and maintainable Java practices for working professionals.",
                        "Clean Code, SRP, Refactoring",
                        "Write maintainable production code with clear responsibilities."
                ),
                catalogCourse(
                        computing,
                        "Software Construction",
                        CourseLevel.INTERMEDIATE,
                        "Design Patterns in Practice",
                        "Apply Gang of Four patterns to real alumni project scenarios.",
                        "Strategy, Observer, Builder",
                        "Select and justify design patterns for extensible systems."
                ),
                catalogCourse(
                        computing,
                        "Software Construction",
                        CourseLevel.ADVANCED,
                        "Advanced Software Architecture",
                        "Scale alumni engineering skills to distributed system design.",
                        "Architecture, Scalability, Trade-offs",
                        "Evaluate architectural trade-offs for enterprise systems."
                ),
                catalogCourse(
                        computing,
                        "Web Development Technologies",
                        CourseLevel.BEGINNER,
                        "Modern Web Foundations",
                        "HTTP, REST, and API integration refresher for alumni engineers.",
                        "HTTP, REST, JSON",
                        "Build and consume REST APIs confidently."
                ),
                catalogCourse(
                        computing,
                        "Web Development Technologies",
                        CourseLevel.INTERMEDIATE,
                        "Full-Stack Integration Workshop",
                        "Connect Swing or web frontends to backend services with robust error handling.",
                        "MVC, API Integration, Error Handling",
                        "Integrate external APIs with graceful degradation."
                ),
                catalogCourse(
                        computing,
                        "Web Development Technologies",
                        CourseLevel.ADVANCED,
                        "Cloud-Ready Web Systems",
                        "Prepare alumni projects for deployment and horizontal scaling.",
                        "Stateless APIs, CORS, Deployment",
                        "Design stateless services suitable for cloud deployment."
                ),
                catalogCourse(
                        computing,
                        "Software Testing",
                        CourseLevel.BEGINNER,
                        "Testing Essentials for Professionals",
                        "JUnit 5 fundamentals and clean test design for alumni developers.",
                        "JUnit 5, Unit Testing, Assertions",
                        "Author readable unit tests with clear naming conventions."
                ),
                catalogCourse(
                        computing,
                        "Software Testing",
                        CourseLevel.INTERMEDIATE,
                        "Integration and Coverage Strategy",
                        "System tests, JaCoCo coverage, and quality gates for team projects.",
                        "Integration Testing, JaCoCo, Test Strategy",
                        "Plan test suites that cover critical integration paths."
                ),
                catalogCourse(
                        computing,
                        "Software Testing",
                        CourseLevel.ADVANCED,
                        "Quality Engineering Leadership",
                        "Lead testing strategy for alumni engineering teams and CI pipelines.",
                        "CI/CD, Test Automation, Quality Leadership",
                        "Define quality standards for long-lived software products."
                ),
                catalogCourse(
                        computing,
                        "Data Analytics",
                        CourseLevel.BEGINNER,
                        "Data Literacy for Alumni Professionals",
                        "Understand data types, dashboards, and business metrics for decision making.",
                        "Data Literacy, KPIs, Visualization Basics",
                        "Interpret workplace dashboards and data summaries confidently."
                ),
                catalogCourse(
                        computing,
                        "Data Analytics",
                        CourseLevel.INTERMEDIATE,
                        "Analytics with Python and SQL",
                        "Query, clean, and analyse datasets for alumni project reporting.",
                        "SQL, Python, Data Cleaning",
                        "Produce reliable analytics outputs from structured datasets."
                ),
                catalogCourse(
                        computing,
                        "Data Analytics",
                        CourseLevel.ADVANCED,
                        "Machine Learning for Decision Makers",
                        "Apply supervised learning concepts to alumni business use cases.",
                        "Machine Learning, Model Evaluation, Ethics",
                        "Evaluate ML solutions for practical business impact."
                ),
                catalogCourse(
                        computing,
                        "Cybersecurity",
                        CourseLevel.BEGINNER,
                        "Security Awareness for Professionals",
                        "Recognise phishing, password risks, and safe workplace digital habits.",
                        "Security Awareness, Password Hygiene, Phishing",
                        "Apply daily security habits to reduce personal and team risk."
                ),
                catalogCourse(
                        computing,
                        "Cybersecurity",
                        CourseLevel.INTERMEDIATE,
                        "Application Security Fundamentals",
                        "Secure coding basics, authentication, and common vulnerability patterns.",
                        "OWASP, Authentication, Input Validation",
                        "Identify and mitigate common application security risks."
                ),
                catalogCourse(
                        computing,
                        "Cybersecurity",
                        CourseLevel.ADVANCED,
                        "Cloud Security Architecture",
                        "Design secure cloud deployments with monitoring and incident response.",
                        "Cloud Security, IAM, Incident Response",
                        "Architect secure cloud services with layered defences."
                ),
                catalogCourse(
                        professional,
                        "Project Management & Leadership",
                        CourseLevel.BEGINNER,
                        "Agile Foundations for Alumni Teams",
                        "Scrum rituals, backlog basics, and collaborative delivery for alumni squads.",
                        "Agile, Scrum, Backlog Management",
                        "Participate effectively in agile delivery ceremonies."
                ),
                catalogCourse(
                        professional,
                        "Project Management & Leadership",
                        CourseLevel.INTERMEDIATE,
                        "Stakeholder Management Workshop",
                        "Communication plans, expectation setting, and cross-team alignment.",
                        "Stakeholder Mapping, Communication, Risk Awareness",
                        "Manage stakeholder expectations across project phases."
                ),
                catalogCourse(
                        professional,
                        "Project Management & Leadership",
                        CourseLevel.ADVANCED,
                        "Strategic Technology Leadership",
                        "Lead technology initiatives with roadmap planning and change management.",
                        "Roadmapping, Change Leadership, Portfolio Thinking",
                        "Lead technology change with strategic clarity and team alignment."
                ),
                catalogCourse(
                        professional,
                        "Professional Communication",
                        CourseLevel.BEGINNER,
                        "Professional Communication Essentials",
                        "Write clearly, present confidently, and collaborate across workplace teams.",
                        "Business Writing, Presentations, Team Communication",
                        "Communicate professionally in workplace writing and presentations."
                ),
                catalogCourse(
                        professional,
                        "Career Development & Networking",
                        CourseLevel.BEGINNER,
                        "Career Planning for Alumni Professionals",
                        "Map career goals, build networks, and position yourself for growth after graduation.",
                        "Career Mapping, Networking, Personal Branding",
                        "Create a practical career development plan with professional networking habits."
                ),
                catalogCourse(
                        professional,
                        "Career Development & Networking",
                        CourseLevel.INTERMEDIATE,
                        "Executive Presence and Alumni Networks",
                        "Leverage alumni communities, mentors, and industry connections for career advancement.",
                        "Mentorship, Alumni Networks, Career Transitions",
                        "Use alumni and mentor networks to support career transitions."
                ),
                catalogCourse(
                        professional,
                        "Career Development & Networking",
                        CourseLevel.ADVANCED,
                        "Strategic Career Leadership",
                        "Lead talent development initiatives and shape long-term career pathways for teams.",
                        "Talent Development, Career Coaching, Workforce Planning",
                        "Design career development programmes that support organisational growth."
                ),
                catalogCourse(
                        professional,
                        "Innovation & Entrepreneurship",
                        CourseLevel.BEGINNER,
                        "Innovation Mindset for Professionals",
                        "Apply design thinking and creative problem solving in workplace projects.",
                        "Design Thinking, Ideation, Problem Framing",
                        "Generate and evaluate innovative ideas in professional settings."
                ),
                catalogCourse(
                        professional,
                        "Innovation & Entrepreneurship",
                        CourseLevel.INTERMEDIATE,
                        "Entrepreneurship Essentials for Alumni",
                        "Validate business ideas, build lean plans, and pitch to stakeholders.",
                        "Lean Startup, Business Models, Pitching",
                        "Develop a lean business case for an alumni-led venture idea."
                ),
                catalogCourse(
                        professional,
                        "Innovation & Entrepreneurship",
                        CourseLevel.ADVANCED,
                        "Scaling Alumni Ventures",
                        "Grow startup initiatives with funding strategy, partnerships, and operational leadership.",
                        "Venture Scaling, Funding, Operational Leadership",
                        "Lead the scaling of an innovative venture with stakeholder alignment."
                ),
                catalogCourse(
                        social,
                        "Social Research Methods",
                        CourseLevel.BEGINNER,
                        "Introduction to Social Research",
                        "Understand surveys, interviews, and evidence in social science practice.",
                        "Surveys, Interviews, Evidence",
                        "Design simple social research questions and interpret findings."
                ),
                catalogCourse(
                        social,
                        "Social Research Methods",
                        CourseLevel.INTERMEDIATE,
                        "Applied Social Research Design",
                        "Plan mixed-method studies for alumni community and workplace projects.",
                        "Mixed Methods, Sampling, Ethics",
                        "Plan ethical social research suitable for professional contexts."
                ),
                catalogCourse(
                        social,
                        "Behaviour & Society",
                        CourseLevel.BEGINNER,
                        "Behaviour in Modern Society",
                        "Explore group behaviour, culture, and social influence for alumni leaders.",
                        "Group Behaviour, Culture, Social Influence",
                        "Explain how social context shapes workplace and community behaviour."
                ),
                catalogCourse(
                        social,
                        "Behaviour & Society",
                        CourseLevel.INTERMEDIATE,
                        "Society and Policy Awareness",
                        "Connect social trends with policy choices and organisational decisions.",
                        "Policy Literacy, Social Trends, Inclusion",
                        "Interpret social trends when making policy-aware decisions."
                ),
                catalogCourse(
                        social,
                        "Economics & Public Policy",
                        CourseLevel.BEGINNER,
                        "Economics for Everyday Decisions",
                        "Understand supply, demand, incentives, and public policy impacts on organisations.",
                        "Microeconomics, Incentives, Market Basics",
                        "Apply basic economic reasoning to workplace and policy questions."
                ),
                catalogCourse(
                        social,
                        "Economics & Public Policy",
                        CourseLevel.INTERMEDIATE,
                        "Public Policy and Organisational Strategy",
                        "Read policy changes and assess their impact on industry and community outcomes.",
                        "Public Policy, Regulation, Impact Analysis",
                        "Assess how public policy shapes organisational strategy."
                ),
                catalogCourse(
                        social,
                        "Economics & Public Policy",
                        CourseLevel.ADVANCED,
                        "Economic Leadership in Complex Systems",
                        "Evaluate macroeconomic trends and policy trade-offs for senior decision makers.",
                        "Macroeconomics, Policy Trade-offs, Strategic Foresight",
                        "Lead policy-aware decisions under complex economic conditions."
                ),
                catalogCourse(
                        social,
                        "Cultural Studies & Diversity",
                        CourseLevel.BEGINNER,
                        "Cultural Awareness in Modern Workplaces",
                        "Explore identity, diversity, and cross-cultural communication for alumni teams.",
                        "Culture, Identity, Inclusion",
                        "Demonstrate cultural awareness in diverse workplace interactions."
                ),
                catalogCourse(
                        social,
                        "Cultural Studies & Diversity",
                        CourseLevel.INTERMEDIATE,
                        "Diversity and Ethical Leadership",
                        "Lead inclusive teams and address bias in organisational decision making.",
                        "Inclusive Leadership, Bias Awareness, Ethics",
                        "Lead inclusive teams with ethical awareness of diversity issues."
                ),
                catalogCourse(
                        social,
                        "Cultural Studies & Diversity",
                        CourseLevel.ADVANCED,
                        "Global Citizenship and Cultural Strategy",
                        "Shape organisational culture and community engagement across diverse global contexts.",
                        "Global Citizenship, Cultural Strategy, Community Engagement",
                        "Develop cultural strategy that strengthens inclusion at organisational scale."
                ),
                catalogCourse(
                        natural,
                        "Scientific Literacy",
                        CourseLevel.BEGINNER,
                        "Scientific Thinking for Professionals",
                        "Read evidence, evaluate claims, and apply scientific reasoning at work.",
                        "Scientific Method, Evidence, Critical Reading",
                        "Evaluate scientific claims using evidence and sound reasoning."
                ),
                catalogCourse(
                        natural,
                        "Scientific Literacy",
                        CourseLevel.INTERMEDIATE,
                        "Quantitative Science in Daily Life",
                        "Use measurement, uncertainty, and data interpretation in practical settings.",
                        "Measurement, Uncertainty, Data Interpretation",
                        "Interpret quantitative scientific information in professional settings."
                ),
                catalogCourse(
                        natural,
                        "Environment & Sustainability",
                        CourseLevel.BEGINNER,
                        "Environment and Sustainability Basics",
                        "Understand ecosystems, resources, and sustainability choices for organisations.",
                        "Ecosystems, Resources, Sustainability",
                        "Explain core environmental concepts for sustainable decision making."
                ),
                catalogCourse(
                        natural,
                        "Environment & Sustainability",
                        CourseLevel.INTERMEDIATE,
                        "Applied Environmental Stewardship",
                        "Assess environmental impact and sustainability practices in alumni workplaces.",
                        "Impact Assessment, Green Practice, Stewardship",
                        "Recommend practical sustainability improvements in workplace settings."
                ),
                catalogCourse(
                        natural,
                        "Physics in Everyday Life",
                        CourseLevel.BEGINNER,
                        "Physics Concepts for Professionals",
                        "Understand motion, energy, and forces behind everyday technology and systems.",
                        "Motion, Energy, Forces",
                        "Explain basic physics principles behind common technologies."
                ),
                catalogCourse(
                        natural,
                        "Physics in Everyday Life",
                        CourseLevel.INTERMEDIATE,
                        "Applied Physics in Engineering Decisions",
                        "Use physical principles when evaluating products, safety, and system performance.",
                        "Mechanics, Thermodynamics, Safety",
                        "Apply physics reasoning to practical engineering and product decisions."
                ),
                catalogCourse(
                        natural,
                        "Physics in Everyday Life",
                        CourseLevel.ADVANCED,
                        "Advanced Physics for Technology Leaders",
                        "Evaluate emerging technologies using advanced physical models and risk analysis.",
                        "Advanced Mechanics, Energy Systems, Technology Risk",
                        "Assess advanced technology proposals using rigorous physics-based reasoning."
                ),
                catalogCourse(
                        natural,
                        "Life Sciences for Professionals",
                        CourseLevel.BEGINNER,
                        "Biology Essentials for Professionals",
                        "Learn cells, health science basics, and biological systems relevant to industry.",
                        "Cells, Human Biology, Health Basics",
                        "Describe core biological concepts relevant to health and industry."
                ),
                catalogCourse(
                        natural,
                        "Life Sciences for Professionals",
                        CourseLevel.INTERMEDIATE,
                        "Life Sciences in Workplace Innovation",
                        "Connect biotechnology, health trends, and life science ethics to business contexts.",
                        "Biotechnology, Health Trends, Bioethics",
                        "Evaluate life science innovations for professional and ethical impact."
                ),
                catalogCourse(
                        natural,
                        "Life Sciences for Professionals",
                        CourseLevel.ADVANCED,
                        "Life Sciences Strategy for Industry Leaders",
                        "Guide biotechnology adoption, health innovation, and ethical governance in organisations.",
                        "Biotech Strategy, Health Innovation, Governance",
                        "Lead life science innovation initiatives with ethical and strategic clarity."
                )
        );
    }

}
