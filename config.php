<?php
$connect = mysqli_connect("localhost", "root", "", "pab_2026_crud");
if (!$connect) {
    die("Koneksi gagal: " . mysqli_connect_error());
}
