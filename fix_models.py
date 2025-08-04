#!/usr/bin/env python3
import os
import re

def fix_model_file(file_path):
    """Corrige un fichier modèle en supprimant Lombok et ajoutant les getters/setters"""
    
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # Supprimer les imports Lombok
    content = re.sub(r'import lombok\..*?;\n', '', content)
    
    # Supprimer les annotations Lombok
    content = re.sub(r'@Data\n', '', content)
    content = re.sub(r'@NoArgsConstructor\n', '', content)
    content = re.sub(r'@AllArgsConstructor\n', '', content)
    
    # Trouver les champs privés
    field_pattern = r'private\s+(\w+(?:<[^>]+>)?)\s+(\w+);'
    fields = re.findall(field_pattern, content)
    
    # Ajouter les constructeurs et getters/setters
    class_end = content.rfind('}')
    if class_end != -1:
        # Constructeur par défaut
        constructors = "\n    // Constructeurs\n    public " + os.path.basename(file_path).replace('.java', '') + "() {}\n"
        
        # Getters et Setters
        getters_setters = "\n    // Getters et Setters\n"
        for field_type, field_name in fields:
            # Getter
            getter_name = field_name
            if field_type == 'boolean':
                getter_name = 'is' + field_name[0].upper() + field_name[1:]
            else:
                getter_name = 'get' + field_name[0].upper() + field_name[1:]
            
            getters_setters += f"""    public {field_type} {getter_name}() {{
        return {field_name};
    }}
    
    public void set{field_name[0].upper() + field_name[1:]}({field_type} {field_name}) {{
        this.{field_name} = {field_name};
    }}
    
"""
        
        # Insérer avant la dernière accolade
        content = content[:class_end] + constructors + getters_setters + content[class_end:]
    
    # Écrire le fichier corrigé
    with open(file_path, 'w', encoding='utf-8') as f:
        f.write(content)
    
    print(f"✅ Corrigé: {file_path}")

def main():
    """Corrige tous les fichiers modèles"""
    
    # Liste des fichiers à corriger
    model_files = [
        "src/main/java/com/fastcleaning/model/PointCollecte.java",
        "src/main/java/com/fastcleaning/model/Notification.java",
        "src/main/java/com/fastcleaning/model/HistoriqueCollecte.java",
        "src/main/java/com/fastcleaning/model/Collecte.java",
        "src/main/java/com/fastcleaning/model/Tournee.java",
        "src/main/java/com/fastcleaning/model/Reclamation.java",
    ]
    
    for file_path in model_files:
        if os.path.exists(file_path):
            fix_model_file(file_path)
        else:
            print(f"❌ Fichier non trouvé: {file_path}")

if __name__ == "__main__":
    main() 