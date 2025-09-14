package com.sundevilcafeteria.services;

import java.util.ArrayList;
import java.util.List;

import com.sundevilcafeteria.models.MenuItem;

public class MenuService {
    private static MenuService instance;
    private final List<MenuItem> menuItems = new ArrayList<>();

    private MenuService() {}

    public static MenuService getInstance() {
        if (instance == null) {
            instance = new MenuService();
        }
        return instance;
    }

    public List<MenuItem> getAllMenuItems() {
        return new ArrayList<>(menuItems);
    }

    public void addMenuItem(MenuItem item) {
        menuItems.add(item);
    }

    public void removeMenuItem(MenuItem item) {
        menuItems.remove(item);
    }

    public void editMenuItem(MenuItem oldItem, MenuItem newItem) {
        int idx = menuItems.indexOf(oldItem);
        if (idx != -1) {
            menuItems.set(idx, newItem);
        }
    }

    // For demo: add some initial menu items
    public void addDemoItems() {
        if (menuItems.isEmpty()) {
            // Breakfast
            addMenuItem(new MenuItem("Pancakes", "Fluffy pancakes served with butter and maple syrup, often accompanied by bacon or sausage.", "Breakfast", 8.99));
            addMenuItem(new MenuItem("Eggs Benedict", "Poached eggs served on English muffins with Canadian bacon or ham, topped with hollandaise sauce.", "Breakfast", 12.99));
            addMenuItem(new MenuItem("Omelets", "Fluffy eggs folded over a variety of fillings such as cheese, vegetables, bacon, ham, or mushrooms.", "Breakfast", 10.99));
            addMenuItem(new MenuItem("French Toast", "Slices of bread dipped in a mixture of eggs and milk, then grilled until golden brown and served with syrup and powdered sugar.", "Breakfast", 9.99));
            addMenuItem(new MenuItem("Breakfast Burrito", "Tortilla filled with scrambled eggs, cheese, potatoes, and a choice of bacon, sausage, or chorizo, often served with salsa and sour cream.", "Breakfast", 11.99));
            addMenuItem(new MenuItem("Bagel with Lox", "Toasted bagel topped with cream cheese, smoked salmon (lox), capers, red onion, and sometimes tomato slices.", "Breakfast", 13.99));
            addMenuItem(new MenuItem("Biscuits and Gravy", "Flaky biscuits topped with creamy sausage gravy, served hot and often accompanied by eggs.", "Breakfast", 8.99));
            addMenuItem(new MenuItem("Belgian Waffles", "Crispy waffles topped with whipped cream, fresh berries, and maple syrup.", "Breakfast", 10.99));
            addMenuItem(new MenuItem("Breakfast Sandwich", "English muffin, biscuit, or croissant filled with eggs, cheese, and a choice of sausage, bacon, or ham.", "Breakfast", 7.99));
            addMenuItem(new MenuItem("Greek Yogurt Parfait", "Layers of Greek yogurt, granola, and fresh berries or fruit, sometimes drizzled with honey or maple syrup.", "Breakfast", 6.99));

            // Lunch
            addMenuItem(new MenuItem("Cheeseburger", "Classic American favorite, typically served with lettuce, tomato, onion, pickles, and condiments on a bun.", "Lunch", 12.99));
            addMenuItem(new MenuItem("Club Sandwich", "Triple-decker sandwich with layers of turkey or chicken, bacon, lettuce, tomato, and mayo on toasted bread.", "Lunch", 13.99));
            addMenuItem(new MenuItem("Caesar Salad", "Romaine lettuce tossed with Caesar dressing, croutons, and Parmesan cheese, often topped with grilled chicken or shrimp.", "Lunch", 11.99));
            addMenuItem(new MenuItem("BBQ Ribs", "Slow-cooked pork or beef ribs slathered in barbecue sauce, served with coleslaw and cornbread.", "Lunch", 18.99));
            addMenuItem(new MenuItem("Philly Cheesesteak", "Sliced steak, often with grilled onions and peppers, topped with melted cheese on a hoagie roll.", "Lunch", 14.99));
            addMenuItem(new MenuItem("New England Clam Chowder", "Cream-based soup with clams, potatoes, onions, and celery, seasoned with herbs and spices.", "Lunch", 9.99));
            addMenuItem(new MenuItem("Cobb Salad", "Mixed greens topped with grilled chicken, bacon, avocado, hard-boiled eggs, tomatoes, blue cheese, and vinaigrette dressing.", "Lunch", 12.99));
            addMenuItem(new MenuItem("Pulled Pork Sandwich", "Slow-cooked pork shoulder shredded and mixed with barbecue sauce, served on a bun with pickles and coleslaw.", "Lunch", 11.99));
            addMenuItem(new MenuItem("Fish Tacos", "Soft corn tortillas filled with grilled or fried fish, cabbage slaw, avocado, salsa, and lime.", "Lunch", 13.99));

            // Dinner
            addMenuItem(new MenuItem("Shrimp Scampi", "Shrimp sautéed in garlic butter and white wine sauce, served over linguine pasta with a sprinkle of Parmesan cheese and parsley.", "Dinner", 22.99));
            addMenuItem(new MenuItem("BBQ Brisket", "Slow-smoked beef brisket served with coleslaw, baked beans, cornbread, and pickles.", "Dinner", 24.99));
            addMenuItem(new MenuItem("Vegetarian Lasagna", "Layers of pasta filled with ricotta cheese, spinach, mushrooms, and marinara sauce, topped with mozzarella cheese and baked until golden.", "Dinner", 16.99));
            addMenuItem(new MenuItem("Stuffed Bell Peppers", "Bell peppers stuffed with a mixture of ground beef or turkey, rice, tomatoes, and cheese, baked until tender.", "Dinner", 18.99));
            addMenuItem(new MenuItem("Lobster Tail Dinner", "Broiled or grilled lobster tail served with drawn butter, roasted potatoes or rice, steamed vegetables, and a wedge of lemon.", "Dinner", 32.99));
            addMenuItem(new MenuItem("Taco Night", "Build-your-own taco dinner with seasoned ground beef or chicken, soft or crispy taco shells, lettuce, tomatoes, cheese, salsa, sour cream, and guacamole.", "Dinner", 15.99));
            addMenuItem(new MenuItem("Buffalo Wings", "Deep-fried chicken wings coated in spicy buffalo sauce, served with celery sticks and blue cheese dressing.", "Dinner", 14.99));
            addMenuItem(new MenuItem("Steakhouse Dinner", "A classic American favorite featuring a grilled steak (such as ribeye, filet mignon, or New York strip) served with sides like mashed potatoes, steamed vegetables, and a salad.", "Dinner", 28.99));
            addMenuItem(new MenuItem("Grilled Salmon", "Fresh salmon fillet grilled and served with rice pilaf or roasted potatoes, steamed asparagus, and a lemon wedge.", "Dinner", 26.99));
            addMenuItem(new MenuItem("Roast Chicken", "Herb-roasted or rotisserie chicken served with mashed potatoes, gravy, roasted vegetables, and a side of cranberry sauce.", "Dinner", 20.99));
            addMenuItem(new MenuItem("Spaghetti and Meatballs", "Spaghetti pasta topped with marinara sauce and meatballs, served with garlic bread and a side salad.", "Dinner", 16.99));

            // Beverages
            addMenuItem(new MenuItem("Coffee", "Whether black, with cream and sugar, or as specialty drinks like lattes and cappuccinos.", "Beverages", 3.99));
            addMenuItem(new MenuItem("Iced Tea", "Served sweetened or unsweetened with lemon.", "Beverages", 2.99));
            addMenuItem(new MenuItem("Soda (Soft Drinks)", "Varieties like cola (Coca-Cola, Pepsi), lemon-lime (Sprite, 7UP), root beer.", "Beverages", 2.49));
            addMenuItem(new MenuItem("Craft Beer", "With a growing craft brewery scene.", "Beverages", 5.99));
            addMenuItem(new MenuItem("Bottled Water", "Both still or sparkling.", "Beverages", 1.99));
        }
    }
} 