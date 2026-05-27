**Osmium Engine**

The Osmium Engine, not to be confused with the *other* Osmium Engine (which is also by me), is a small 3D Graphics Engine, but it also has minor support for Scenes, meaning it can also be referred to as a Game Engine if you will.

*About (unimportant blog-like backstory, not really relevant)*

I made the engine alongside my ABA (40 page essay every student has to write finishing secondary school) which was about the entire process of 3D Graphics, back from defining triangle groups all the way up to shading and more. My only previous experience with writing a 3D Renderer was to use raycasting, which essentially means that for every pixel on the screen, a linear function is created. For every one of those linear functions, we now check if it ever hits something, and if it does, a pixel gets painted with the specific color of whatever the ray hit. (Retrospectively, I realized that this is really just a LiDAR scan, which self driving cars use to detect obstacles around them, so that's kind of cool I guess). This was obviously super slow. I don't recall exactly, but i believe to have calculated every rendered frame to need 17 million calculations. No texture mapping, no lighting, no antialiasing, nothing. Embarrassing. That lead me to this project.

*Setup*

I wrote this in vanilla Java, meaning as long as you have the Standard-JDK, you're good to go. To start, clone the repo and open it (as a maven project in case that's needed on your IDE). You can create a new Scene class

[imma keep going in a second let me breath real quick]
