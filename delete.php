<?php
include 'config.php';

$id = $_POST['id'];
$query = "DELETE FROM mahasiswa WHERE id='$id'";
if (mysqli_query($connect, $query)) {
    echo json_encode(["status" => "success", "message" => "Data dihapus"]);
} else {
    echo json_encode(["status" => "error", "message" => "Gagal menghapus data: " . mysqli_error($connect)]);
}
?>