package com.eduardo.Indie_project;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;


/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main implements ApplicationListener {
    Texture backgroundTexture;
    FitViewport viewport;
    Rectangle playerRectangle;
    Circle bulletCircle;
    Sprite bulletSprite;
    Texture bulletTexture;
    Sprite playerSprite;
    Texture playerTexture;
    SpriteBatch spriteBatch;
    Array<BulletSprite> bulletSprites;
    float bulletTimer;



    @Override
    public void create() {
        //Viewport and Sprite batch init
        viewport = new FitViewport(8, 5);
        spriteBatch = new SpriteBatch(); // init Sprite Batch

        //Shape init
        playerRectangle = new Rectangle(); // init Player rectangle
        bulletCircle = new Circle();

        //Texture init
        backgroundTexture = new Texture("temp_bg.png");
        playerTexture = new Texture("temp_player.png");
        bulletTexture = new Texture("temp_bullet.png");

        //Array init
        bulletSprites = new Array<>();

        //Variable init


        //Sprite init
        playerSprite = new Sprite(playerTexture); // Set player sprite to be based on player texture
        playerSprite.setSize(1,1);

    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        // If the window is minimized on a desktop (LWJGL3) platform, width and height are 0, which causes problems.
        // In that case, we don't resize anything, and wait for the window to be a normal size before updating.
        if(width <= 0 || height <= 0) return;

        // Resize your application here. The parameters represent the new window size.
    }

    @Override
    public void render() {
        input();
        logic();
        draw();
    }

    private void input() {
        float speed = 1.5f;
        float delta = Gdx.graphics.getDeltaTime();

        if (Gdx.input.isKeyPressed(Keys.LEFT)) {
            playerSprite.translateX(-speed * delta);
        } else if (Gdx.input.isKeyPressed(Keys.RIGHT)) {
            playerSprite.translateX(speed * delta);
        }
        if (Gdx.input.isKeyPressed(Keys.UP)) {
            playerSprite.translateY(speed * delta);
        } else if (Gdx.input.isKeyPressed(Keys.DOWN)) {
            playerSprite.translateY(-speed * delta);
        }
    }

    private void logic() {
        // Get world width and height
        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        // Get player width and height
        float playerWidth = playerSprite.getWidth();
        float playerHeight = playerSprite.getHeight();

        // Clamp x and y values to be between 0 and window size
        playerSprite.setX(MathUtils.clamp(playerSprite.getX(), 0, worldWidth - playerWidth));
        playerSprite.setY(MathUtils.clamp(playerSprite.getY(), 0, worldHeight - playerHeight));

        float delta = Gdx.graphics.getDeltaTime();
        playerRectangle.set(playerSprite.getX(), playerSprite.getY(), playerWidth, playerHeight);

        for  (int i = bulletSprites.size - 1; i >= 0; i--) {
            BulletSprite bulletSprite = bulletSprites.get(i);
            float bulletHeight = bulletSprite.getHeight();
            switch (bulletSprite.direction){
                case 1:
                    bulletSprite.translateY(2f * delta);
                    break;
                case 2:
                    bulletSprite.translateY(2f * delta);
                    bulletSprite.translateX(2f * delta);
                    break;
                case 3:
                    bulletSprite.translateX(2f * delta);
                    break;
                case 4:
                    bulletSprite.translateY(-2f * delta);
                    bulletSprite.translateX(2f * delta);
                    break;
                case 5:
                    bulletSprite.translateY(-2f * delta);
                    break;
                case 6:
                    bulletSprite.translateY(-2f * delta);
                    bulletSprite.translateX(-2f * delta);
                    break;
                case 7:
                    bulletSprite.translateX(-2f * delta);
                    break;
                case 8:
                    bulletSprite.translateY(2f * delta);
                    bulletSprite.translateX(-2f * delta);
                    break;
            }

            bulletCircle.set(bulletSprite.getX(), bulletSprite.getY(), bulletHeight);

            if ((bulletSprite.getY() < 0-bulletHeight) || (bulletSprite.getX() < 0-bulletHeight) || (bulletSprite.getY() > worldHeight) || (bulletSprite.getX() > worldWidth)) bulletSprites.removeIndex(i);
        }

        bulletTimer += delta;
        if (bulletTimer >= 1f) {
            bulletTimer = 0;
            createBullet();
        }
    }

    private void draw() {
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        spriteBatch.setProjectionMatrix(viewport.getCamera().combined);
        spriteBatch.begin();

        // store the worldWidth and worldHeight as local variables for brevity
        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        spriteBatch.draw(backgroundTexture, 0, 0, worldWidth, worldHeight);
        playerSprite.draw(spriteBatch);

        for (Sprite bulletSprite : bulletSprites) {
            bulletSprite.draw(spriteBatch);
        }

        spriteBatch.end();
    }
    /**
     * Creates a new bullet sprite and adds it to the list of active bullets.
     * The bullet is positioned at the center of the player sprite.
     *
     * <p>Requirement:</p>
     * <ul>
     *   <li>The {@code bulletSprites} list must be initialized before calling this method.</li>
     * </ul>
     */
    private void createBullet() {
        float bulletWidth = 0.25f;
        float bulletHeight = 0.25f;
        float playerX = playerSprite.getX();
        float playerY = playerSprite.getY();

        BulletSprite bulletSprite = new BulletSprite(bulletTexture);
        bulletSprite.setSize(bulletWidth, bulletHeight);
        bulletSprite.setX(playerX + 0.5f - (bulletWidth / 2));
        bulletSprite.setY(playerY + 0.5f - (bulletHeight / 2));
        bulletSprites.add(bulletSprite);
    }

    public class BulletSprite extends Sprite {
        // Your custom variable
       public int direction = MathUtils.random(1, 8);

        // Constructor that takes an AtlasRegion or TextureRegion
        public BulletSprite(Texture region) {
            super(region);
            // You can also initialize variables here
        }
    }


    @Override
    public void pause() {
        // Invoked when your application is paused.
    }

    @Override
    public void resume() {
        // Invoked when your application is resumed after pause.
    }

    @Override
    public void dispose() {
        // Destroy application's resources here.
    }
}
