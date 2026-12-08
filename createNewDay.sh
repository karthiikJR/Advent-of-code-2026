#!/bin/bash
day=$1

folder_name="${day/Day/Day }"

echo "$folder_name"

mkdir "$folder_name"

touch "$folder_name"/input.txt
touch "$folder_name"/example.txt
touch "$folder_name"/"$day".java
