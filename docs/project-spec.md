## AutoJobs Project Specification

## PROBLEM:
Jobseekers waste a lot of time searching jobs or internships:

- visiting multiple job portals and search for jobs individually.
- manually filtering jobs based on their preferences (location, salary, skills, etc) on each portal.
- tracking of application deadlines and follow up on applications.
- manually updating their resumes and cover letters for each application.
- applying to jobs that are not relevant to their skills or interests.
- answering repetitive questions in applications that could be automated.
- lack of personalized job recommendations based on their skills, experience, and preferences.


This creates waste of time and effort for jobseekers, leading to frustration and missed opportunities.
AutoJobs provide ONE platform for fast, efficient job searching and application management.

## USERS:

- **Everyday Job Seekers**:
    Individuals actively seeking employment or internships who want to streamline their job search process.
- **Students and Recent Graduates**:
    Those entering the job market for the first time, looking for internships or entry-level positions.
- **Career Changers**:
    Professionals looking to transition into a new field or industry, seeking relevant job opportunities.


## FEATURES:

Here is list of features that AutoJobs will provide to its users:

A. **Search**
    Powerful search functionality to find jobs and internships across:
    - multiple portals with filters for location, salary, skills, and more.
B.**Authentication**
    Secure user authentication and authorization for personalized experiences.
C. **Application Management**
    - Track application deadlines and follow-ups.
    - Manage resumes and cover letters for each application.
D. **Personalized Recommendations**
    - Provide job recommendations based on skills, experience, and preferences. 
E. **Automated Responses**
    - Automate responses to repetitive application questions.
F. **Notifications**
    - Notify users about new job postings, application status updates, and deadlines.
G. **Analytics**
    - Provide insights into application success rates, popular job categories, and user engagement.
H. **AI Features**
    - resume optimization
    - interview preparation
    - skill assessment.
    - skill gap analysis
    - career path suggestions
    - job market trends analysis


## DATA :

This is rough outline of the data that AutoJobs will use to provide its features:

**USER**
- id
- name
- email
- password
- resume
- cover letter


**PREFERENCES**
- user_id   
- location
- salary range
- skills
- job type (full-time, part-time, internship, etc)
- industry
- experience level (entry-level, mid-level, senior-level)


## TECH STACK:
- Spring Boot 4.2.0 (Java 21, Gradle Kotlin DSL)
- Thymleaf for server-side rendering of HTML templates
- 


**Database**
- PostgreSQL with Flyway for database migrations
- Redis for caching and session management(maybe)


**AI Integration**
- OpenCode BigPickle

## UI/UX:
**General**

- Modern, minimal, developer-focused
- Dark mode by default, light mode optional
- Clean typography, generous whitespace
- Subtle borders and shadows
- Reference: Notion, Linear, Raycast
- Syntax highlighting for codeblocks

**Layout**

- Sidebar + main content (collapsible sidebar)
- Sidebar: Item types with links to items (Snippets, commands, etc), latest collections
- Main: Grid of color coded collection cards based on the items they hold the most of (background color). Items display under collections in color coded cards (border color)
- Individual items open in a quick to access drawer

**Type Colors & Icons**

- Snippet Color: #3b82f6 (blue)
- Snippet Icon: Code
- Prompt Color: #8b5cf6 (purple)
- Prompt Icon: Sparkles
- Command Color: #f97316 (orange)
- Command Icon: Terminal
- Note Color: #fde047 (yellow)
- Note Icon: StickyNote
- File Color: #6b7280 (gray)
- File Icon: File
- Image Color: #ec4899 (pink)
- Image Icon: Image
- Link Color: #10b981 (emerald)
- Link Icon: Link

**Responsive**

- Desktop-first but mobile usable
- Sidebar becomes drawer on mobile

**Micro-interactions:**

- Smooth transitions
- Hover states on cards
- Toast notifications for actions
- Loading skeletons
